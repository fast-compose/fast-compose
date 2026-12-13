package ma7moud3ly.fast.compose.bindings.media

import kotlin.io.encoding.Base64

/** Plays one WAV or MP3 sound through the platform's own audio API. */
internal interface SoundPlayer {
    /** Plays from where [pause] stopped when [resume], otherwise from the beginning. */
    fun play(resume: Boolean)

    fun pause()

    /** Stops and goes back to the beginning. */
    fun stop()

    fun setLoop(loop: Boolean)

    /** [volume] is from 0 (silent) to 1 (full). */
    fun setVolume(volume: Float)

    fun release()
}

/**
 * A player for the [bytes] of a file in [format], or null when the platform can't open them. It calls [onEnded] when
 * the sound reaches its end without looping.
 */
internal expect fun soundPlayer(bytes: ByteArray, format: SoundFormat, onEnded: () -> Unit): SoundPlayer?

/** A player that streams [url] itself, or null when the platform plays the downloaded bytes instead. */
internal expect fun streamingSoundPlayer(url: String, onEnded: () -> Unit): SoundPlayer?

/** The formats every platform plays. */
internal enum class SoundFormat(val mimeType: String) {
    Wav("audio/wav"),
    Mp3("audio/mpeg"),
    ;

    companion object {
        /** The format of [bytes], from their first bytes, or null when they are neither WAV nor MP3. */
        fun of(bytes: ByteArray): SoundFormat? = when {
            bytes.size >= 12 && bytes.startsWith("RIFF", 0) && bytes.startsWith("WAVE", 8) -> Wav
            bytes.size >= 3 && bytes.startsWith("ID3", 0) -> Mp3
            // An MPEG audio frame starts with 11 set bits.
            bytes.size >= 2 && bytes[0] == 0xFF.toByte() && (bytes[1].toInt() and 0xE0) == 0xE0 -> Mp3
            else -> null
        }

        private fun ByteArray.startsWith(text: String, offset: Int): Boolean =
            text.indices.all { this[offset + it] == text[it].code.toByte() }
    }
}

/** A `data:` URL holding [bytes], for players that take a URL. */
internal fun soundDataUrl(bytes: ByteArray, format: SoundFormat): String =
    "data:${format.mimeType};base64,${Base64.encode(bytes)}"
