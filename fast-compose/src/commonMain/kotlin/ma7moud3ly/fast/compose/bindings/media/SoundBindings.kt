package ma7moud3ly.fast.compose.bindings.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.readRawBytes
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import ma7moud3ly.fast.compose.bindings.resources.LocalResourceEnvironment
import ma7moud3ly.fast.compose.bindings.resources.LocalResourceProvider
import ma7moud3ly.fast.compose.bindings.resources.ResourceFolder
import ma7moud3ly.fast.compose.bindings.resources.ResourceRef
import ma7moud3ly.fast.compose.bindings.resources.ResourceSelection
import ma7moud3ly.fast.compose.interpreter.Args
import ma7moud3ly.fast.compose.interpreter.BindingPack
import ma7moud3ly.fast.compose.interpreter.Registry

/**
 * Sound for scripts: `rememberSound(source, loop, volume)` loads a WAV or MP3 file, and the returned `Sound` has
 * `play()`, `pause()`, `stop()`, `loop`, `volume`, `isPlaying` and `isLoaded`. [source] is a project file such as
 * `"files/theme.mp3"`, `Res.files.theme` or `R.raw.theme`, or an `http`/`https` URL; browsers stream URLs, other
 * platforms download them first.
 */
internal object SoundBindings : BindingPack {
    override fun install(registry: Registry): Unit = registry.sounds()
}

private fun Registry.sounds() {
    type<Sound>("Sound")
    composable("rememberSound(source, loop, volume)") { a -> rememberSound(a) }
    member<Sound>("play") { sound, _ -> sound.play() }
    member<Sound>("pause") { sound, _ -> sound.pause() }
    member<Sound>("stop") { sound, _ -> sound.stop() }
    properties<Sound>(
        "isPlaying" to { it.isPlaying },
        "isLoaded" to { it.isLoaded },
        "loop" to { it.loop },
        "volume" to { it.volume },
    )
    setter<Sound>("loop") { sound, value -> (value as? Boolean)?.let { sound.loop = it } }
    setter<Sound>("volume") { sound, value -> (value as? Number)?.let { sound.volume = it.toFloat() } }
}

@Composable
private fun rememberSound(a: Args): Sound {
    val source = a["source"]
    val loop = a.boolean("loop", false)
    val volume = a.float("volume", 1f)
    val sound = remember(source) { Sound() }
    var problem by remember(source) { mutableStateOf<String?>(null) }
    // Applied when the arguments change, so values the script sets on the sound stay until then.
    remember(sound, loop) { sound.loop = loop }
    remember(sound, volume) { sound.volume = volume }
    DisposableEffect(sound) { onDispose { sound.release() } }

    val url = (source as? String)?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
    if (url != null) {
        LaunchedEffect(sound) { problem = sound.loadUrl(url) }
    } else {
        val ref = when (source) {
            is ResourceRef -> source
            is String -> fileRef(source)
            else -> null
        }
        if (ref == null) {
            a.report("rememberSound needs a file such as \"files/theme.mp3\", Res.files.theme or R.raw.theme, or a URL")
            return sound
        }
        val provider = LocalResourceProvider.current
        val environment = LocalResourceEnvironment.current
        val bytes = provider.bytes(ref.type, ref.name, environment)
        if (bytes == null && !provider.isLoading(ref.type, ref.name, environment)) {
            a.warn("Sound '$ref' is missing; it stays silent")
        }
        LaunchedEffect(sound, bytes) { if (bytes != null) problem = sound.load(bytes) }
    }
    problem?.let { a.warn(it) }
    return sound
}

/** `"files/theme.mp3"` or `"composeResources/files/theme.mp3"` → `files/theme`; null without a folder. */
private fun fileRef(path: String): ResourceRef? {
    val clean = path.replace('\\', '/').substringAfter("composeResources/").trimStart('/')
    val folder = clean.substringBefore('/', missingDelimiterValue = "")
    if (folder.isEmpty()) return null
    return ResourceRef(ResourceFolder.parse(folder).type, ResourceSelection.resourceName(clean.substringAfterLast('/')))
}

/**
 * A sound of a script. `play()` before it has loaded plays it once it has. [loop], [volume], [isPlaying] and
 * [isLoaded] are Compose state, so the UI that reads them updates when they change.
 */
internal class Sound {
    private var player: SoundPlayer? by mutableStateOf(null)
    private var playing by mutableStateOf(false)
    private var loopState by mutableStateOf(false)
    private var volumeState by mutableStateOf(1f)
    private var released = false
    private var paused = false

    var loop: Boolean
        get() = loopState
        set(value) {
            loopState = value
            player?.setLoop(value)
        }

    var volume: Float
        get() = volumeState
        set(value) {
            volumeState = value.coerceIn(0f, 1f)
            player?.setVolume(volumeState)
        }

    val isLoaded: Boolean get() = player != null

    /** True from `play()` until `pause()`, `stop()` or the end of the sound, also while it is still loading. */
    val isPlaying: Boolean get() = playing

    /** Resumes a paused sound; otherwise plays it from the beginning. */
    fun play() {
        if (released) return
        player?.play(resume = paused)
        paused = false
        playing = true
    }

    fun pause() {
        if (!playing) return
        player?.let {
            it.pause()
            paused = true
        }
        playing = false
    }

    fun stop() {
        playing = false
        paused = false
        player?.stop()
    }

    /** Loads a WAV or MP3 file; returns a problem to report, or null. */
    fun load(bytes: ByteArray): String? {
        val format = SoundFormat.of(bytes) ?: return "Sound files must be WAV or MP3; this one stays silent"
        val player = runCatching { soundPlayer(bytes, format, ::ended) }.getOrNull()
            ?: return "This platform can't play this ${format.name.uppercase()} file; it stays silent"
        attach(player)
        return null
    }

    /** Streams [url] where the platform can, or downloads and loads it; returns a problem to report, or null. */
    suspend fun loadUrl(url: String): String? {
        streamingSoundPlayer(url, ::ended)?.let {
            attach(it)
            return null
        }
        val bytes = SoundDownloads.get(url) ?: return "Couldn't download sound '$url'; it stays silent"
        return load(bytes)
    }

    fun release() {
        released = true
        playing = false
        player?.release()
        player = null
    }

    /** Called by the player when the sound reaches its end without looping. */
    private fun ended() {
        playing = false
        paused = false
    }

    private fun attach(newPlayer: SoundPlayer) {
        if (released) {
            newPlayer.release()
            return
        }
        player?.release()
        player = newPlayer
        paused = false
        newPlayer.setLoop(loop)
        newPlayer.setVolume(volume)
        if (playing) newPlayer.play(resume = false)
    }
}

/** Downloads sound files from URLs on platforms that don't stream them. */
private object SoundDownloads {
    private val client by lazy { HttpClient() }

    /** The file at [url], or null when it can't be downloaded. */
    suspend fun get(url: String): ByteArray? = try {
        val response = client.get(url)
        if (response.status.isSuccess()) response.readRawBytes() else null
    } catch (e: CancellationException) {
        throw e
    } catch (_: Throwable) {
        // Also catches a missing HTTP client, e.g. in hosts that leave Ktor out.
        null
    }
}
