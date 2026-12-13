package ma7moud3ly.fast.compose.bindings.media

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import ma7moud3ly.fast.compose.bindings.foundation.FoundationBindings
import ma7moud3ly.fast.compose.bindings.resources.LocalResourceProvider
import ma7moud3ly.fast.compose.bindings.resources.MemoryResources
import ma7moud3ly.fast.compose.bindings.resources.ResourceBindings
import ma7moud3ly.fast.compose.interpreter.Interpreter
import ma7moud3ly.fast.compose.interpreter.Registry
import ma7moud3ly.fast.compose.interpreter.RuntimeError
import ma7moud3ly.fast.compose.parser.KotlinParser
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SoundTest {

    @Test
    fun formats() {
        assertEquals(SoundFormat.Wav, SoundFormat.of(wav()))
        assertEquals(SoundFormat.Mp3, SoundFormat.of("ID3".encodeToByteArray() + ByteArray(10)))
        assertEquals(SoundFormat.Mp3, SoundFormat.of(byteArrayOf(0xFF.toByte(), 0xFB.toByte(), 0x90.toByte(), 0)))
        assertNull(SoundFormat.of("OggS".encodeToByteArray()))
        assertTrue(soundDataUrl(byteArrayOf(1, 2, 3), SoundFormat.Mp3).startsWith("data:audio/mpeg;base64,"))
    }

    @Test
    fun playsOnceLoaded() {
        val sound = Sound()
        sound.volume = 2f
        assertEquals(1f, sound.volume)
        // Played before it has loaded: it plays once it has.
        sound.play()
        assertTrue(sound.isPlaying)
        assertFalse(sound.isLoaded)
        assertNull(sound.load(wav()))
        assertTrue(sound.isLoaded)
        sound.stop()
        assertFalse(sound.isPlaying)
        assertNotNull(sound.load("OggS".encodeToByteArray()))
        sound.release()
        assertFalse(sound.isLoaded)
    }

    @Test
    fun rememberSoundInScripts() {
        val code = """
            @Composable
            fun Screen() {
                val click = rememberSound("files/click.wav", volume = 0.5f)
                val music = rememberSound(Res.files.music, loop = true)
                val missing = rememberSound("files/missing.mp3")
                println("" + click.volume + " " + music.loop + " " + missing.isLoaded)
                click.loop = true
                click.volume = 0.25f
                println("" + click.loop + " " + click.volume)
            }
        """.trimIndent()
        val resources = MemoryResources().apply {
            put("composeResources/files/click.wav", wav())
            put("composeResources/files/music.wav", wav())
        }
        val errors = mutableListOf<RuntimeError>()
        val logs = mutableListOf<String>()
        val program = KotlinParser.parse(code).program
        val registry = Registry().apply { install(FoundationBindings, ResourceBindings, SoundBindings) }
        val interpreter = Interpreter(program, registry, onError = { errors += it }, onLog = { logs += it })
        val scene = ImageComposeScene(200, 200) {
            CompositionLocalProvider(LocalResourceProvider provides resources) {
                interpreter.Render(program.functions.single { it.name == "Screen" })
            }
        }
        try {
            scene.render()
        } finally {
            scene.close()
        }
        assertEquals(listOf("Sound 'files/missing' is missing; it stays silent"), errors.map { it.message }.distinct())
        assertEquals(listOf("0.5 true false", "true 0.25"), logs.take(2))
    }

    /** A WAV file with a few samples of silence: 16-bit mono at 8 kHz. */
    private fun wav(samples: Int = 8): ByteArray {
        val data = samples * 2
        val header = java.nio.ByteBuffer.allocate(44).order(java.nio.ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".encodeToByteArray()); putInt(36 + data); put("WAVE".encodeToByteArray())
            put("fmt ".encodeToByteArray()); putInt(16); putShort(1); putShort(1); putInt(8000); putInt(16000)
            putShort(2); putShort(16)
            put("data".encodeToByteArray()); putInt(data)
        }
        return header.array() + ByteArray(data)
    }
}
