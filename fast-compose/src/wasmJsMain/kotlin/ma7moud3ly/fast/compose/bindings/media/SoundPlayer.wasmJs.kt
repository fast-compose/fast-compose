package ma7moud3ly.fast.compose.bindings.media

internal actual fun soundPlayer(bytes: ByteArray, format: SoundFormat, onEnded: () -> Unit): SoundPlayer? =
    BrowserSoundPlayer(soundDataUrl(bytes, format), onEnded)

/** Browsers stream URLs themselves; the server doesn't need to allow cross-origin requests for playback. */
internal actual fun streamingSoundPlayer(url: String, onEnded: () -> Unit): SoundPlayer? = BrowserSoundPlayer(url, onEnded)

/** The browser's `Audio` element. */
@JsName("Audio")
internal external class AudioElement(src: String) : JsAny {
    var loop: Boolean
    var volume: Double
    var currentTime: Double

    /** Runs when the sound reaches its end without looping. */
    var onended: (() -> Unit)?

    /** A promise; browsers reject it when a page plays sound before the user has clicked or tapped it. */
    fun play(): JsAny?

    fun pause()
}

/** Plays the sound with an `Audio` element. */
private class BrowserSoundPlayer(src: String, onEnded: () -> Unit) : SoundPlayer {
    private val audio = AudioElement(src).apply { onended = onEnded }

    override fun play(resume: Boolean) {
        if (!resume) audio.currentTime = 0.0
        audio.play()
    }

    override fun pause() {
        audio.pause()
    }

    override fun stop() {
        audio.pause()
        audio.currentTime = 0.0
    }

    override fun setLoop(loop: Boolean) {
        audio.loop = loop
    }

    override fun setVolume(volume: Float) {
        audio.volume = volume.toDouble()
    }

    override fun release() {
        audio.onended = null
        audio.pause()
    }
}
