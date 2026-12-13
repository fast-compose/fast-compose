package ma7moud3ly.fast.compose.bindings.media

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioPlayerDelegateProtocol
import platform.darwin.NSObject
import platform.Foundation.NSData
import platform.Foundation.create

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal actual fun soundPlayer(bytes: ByteArray, format: SoundFormat, onEnded: () -> Unit): SoundPlayer? {
    if (bytes.isEmpty()) return null
    val data = bytes.usePinned { NSData.create(bytes = it.addressOf(0), length = bytes.size.toULong()) }
    val player = AVAudioPlayer(data = data, error = null)
    if (!player.prepareToPlay()) return null
    return IosSoundPlayer(player, EndDelegate(onEnded))
}

internal actual fun streamingSoundPlayer(url: String, onEnded: () -> Unit): SoundPlayer? = null

/** Tells the sound when [AVAudioPlayer] reaches the end. */
private class EndDelegate(private val onEnded: () -> Unit) : NSObject(), AVAudioPlayerDelegateProtocol {
    override fun audioPlayerDidFinishPlaying(player: AVAudioPlayer, successfully: Boolean) {
        onEnded()
    }
}

/** Plays the sound with [AVAudioPlayer], from memory. */
private class IosSoundPlayer(
    private val player: AVAudioPlayer,
    // The player holds its delegate weakly, so this keeps it.
    private val delegate: EndDelegate,
) : SoundPlayer {
    init {
        player.delegate = delegate
    }

    override fun play(resume: Boolean) {
        if (!resume) player.currentTime = 0.0
        player.play()
    }

    override fun pause() {
        player.pause()
    }

    override fun stop() {
        player.stop()
        player.currentTime = 0.0
    }

    override fun setLoop(loop: Boolean) {
        player.numberOfLoops = if (loop) -1L else 0L
    }

    override fun setVolume(volume: Float) {
        player.volume = volume
    }

    override fun release() {
        player.stop()
    }
}
