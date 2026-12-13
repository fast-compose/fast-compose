package ma7moud3ly.fast.compose.bindings.media

import android.media.MediaDataSource
import android.media.MediaPlayer

internal actual fun soundPlayer(bytes: ByteArray, format: SoundFormat, onEnded: () -> Unit): SoundPlayer? =
    AndroidSoundPlayer(bytes, onEnded)

internal actual fun streamingSoundPlayer(url: String, onEnded: () -> Unit): SoundPlayer? = null

/** Plays the sound with [MediaPlayer], reading it from memory. */
private class AndroidSoundPlayer(bytes: ByteArray, onEnded: () -> Unit) : SoundPlayer {
    private val player = MediaPlayer().apply {
        setDataSource(BytesDataSource(bytes))
        setOnCompletionListener { onEnded() }
        prepare()
    }

    override fun play(resume: Boolean) {
        if (!resume) player.seekTo(0)
        player.start()
    }

    override fun pause() {
        if (player.isPlaying) player.pause()
    }

    override fun stop() {
        if (player.isPlaying) player.pause()
        player.seekTo(0)
    }

    override fun setLoop(loop: Boolean) {
        player.isLooping = loop
    }

    override fun setVolume(volume: Float) {
        player.setVolume(volume, volume)
    }

    override fun release() {
        player.release()
    }
}

/** A file in memory, for [MediaPlayer]. */
private class BytesDataSource(private val bytes: ByteArray) : MediaDataSource() {
    override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int {
        if (position >= bytes.size) return -1
        val count = minOf(size.toLong(), bytes.size - position).toInt()
        System.arraycopy(bytes, position.toInt(), buffer, offset, count)
        return count
    }

    override fun getSize(): Long = bytes.size.toLong()

    override fun close() {}
}
