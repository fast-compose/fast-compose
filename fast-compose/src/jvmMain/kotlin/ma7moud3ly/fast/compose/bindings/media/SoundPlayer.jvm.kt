package ma7moud3ly.fast.compose.bindings.media

import java.io.ByteArrayInputStream
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioInputStream
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.FloatControl
import javax.sound.sampled.SourceDataLine
import kotlin.math.log10
import fr.delthas.javamp3.Sound as Mp3Stream

internal actual fun soundPlayer(bytes: ByteArray, format: SoundFormat, onEnded: () -> Unit): SoundPlayer? =
    JvmSoundPlayer(bytes, format, onEnded)

internal actual fun streamingSoundPlayer(url: String, onEnded: () -> Unit): SoundPlayer? = null

/**
 * Streams the sound through a [SourceDataLine] on its own thread, decoding as it plays, so memory stays flat for long
 * music. WAV is read by Java Sound; MP3 is decoded by javamp3. Without an audio device, e.g. on a headless server,
 * playing does nothing.
 */
private class JvmSoundPlayer(
    private val bytes: ByteArray,
    private val format: SoundFormat,
    private val onEnded: () -> Unit,
) : SoundPlayer {
    private val lock = Any()

    /** Changes on every start and stop, so an older playing thread knows to end. */
    @Volatile private var generation = 0

    @Volatile private var line: SourceDataLine? = null

    @Volatile private var playing = false

    @Volatile private var paused = false

    @Volatile private var loop = false

    @Volatile private var volume = 1f

    override fun play(resume: Boolean) {
        synchronized(lock) {
            if (resume && paused && playing) {
                paused = false
                line?.start()
                return
            }
            closeLine()
            val current = ++generation
            playing = true
            paused = false
            Thread({ run(current) }, "Fast Compose sound").apply { isDaemon = true }.start()
        }
    }

    override fun pause() {
        synchronized(lock) {
            if (!playing || paused) return
            paused = true
            line?.stop()
        }
    }

    override fun stop() {
        synchronized(lock) {
            generation++
            playing = false
            paused = false
            closeLine()
        }
    }

    override fun setLoop(loop: Boolean) {
        this.loop = loop
    }

    override fun setVolume(volume: Float) {
        this.volume = volume
        line?.let { applyVolume(it) }
    }

    override fun release(): Unit = stop()

    private fun run(current: Int) {
        try {
            do {
                openStream().use { stream ->
                    val newLine = AudioSystem.getSourceDataLine(stream.format)
                    newLine.open(stream.format)
                    synchronized(lock) {
                        if (current != generation) {
                            newLine.close()
                            return
                        }
                        line = newLine
                        applyVolume(newLine)
                        if (!paused) newLine.start()
                    }
                    val frameSize = stream.format.frameSize.coerceAtLeast(1)
                    val buffer = ByteArray(4096 * frameSize)
                    while (current == generation) {
                        val read = stream.read(buffer)
                        if (read < 0) break
                        // Blocks while paused, until play resumes or stop closes the line.
                        newLine.write(buffer, 0, read - read % frameSize)
                    }
                    if (current == generation) newLine.drain()
                    newLine.close()
                }
            } while (loop && current == generation)
        } catch (_: Exception) {
            // No audio device, or a file Java Sound can't read: the sound stays silent.
        } finally {
            val ended = synchronized(lock) {
                (current == generation).also {
                    if (it) {
                        playing = false
                        paused = false
                        line = null
                    }
                }
            }
            if (ended) onEnded()
        }
    }

    /** The sound as 16-bit PCM, which every audio line plays. */
    private fun openStream(): AudioInputStream {
        val input = when (format) {
            SoundFormat.Mp3 -> {
                val start = id3Size(bytes)
                val mp3 = Mp3Stream(ByteArrayInputStream(bytes, start, bytes.size - start))
                AudioInputStream(mp3, mp3.audioFormat, AudioSystem.NOT_SPECIFIED.toLong())
            }
            SoundFormat.Wav -> AudioSystem.getAudioInputStream(ByteArrayInputStream(bytes))
        }
        val source = input.format
        if (source.encoding == AudioFormat.Encoding.PCM_SIGNED && source.sampleSizeInBits == 16) return input
        val pcm = AudioFormat(
            AudioFormat.Encoding.PCM_SIGNED, source.sampleRate, 16, source.channels, source.channels * 2, source.sampleRate,
            false,
        )
        return AudioSystem.getAudioInputStream(pcm, input)
    }

    /**
     * The size of the ID3v2 tag that starts an MP3 file, or 0 without one. javamp3 finds frames by their sync bits,
     * which can also appear in a tag's cover art.
     */
    private fun id3Size(bytes: ByteArray): Int {
        if (bytes.size < 10 || bytes[0] != 'I'.code.toByte() || bytes[1] != 'D'.code.toByte() || bytes[2] != '3'.code.toByte()) return 0
        // The tag size is 4 bytes of 7 bits each, after the version and flags; a footer adds 10 more bytes.
        val size = (6..9).fold(0) { total, index -> (total shl 7) or (bytes[index].toInt() and 0x7F) }
        val footer = if (bytes[5].toInt() and 0x10 != 0) 10 else 0
        return (10 + size + footer).coerceAtMost(bytes.size)
    }

    private fun applyVolume(line: SourceDataLine) {
        if (!line.isControlSupported(FloatControl.Type.MASTER_GAIN)) return
        val gain = line.getControl(FloatControl.Type.MASTER_GAIN) as FloatControl
        val decibels = 20f * log10(volume.coerceAtLeast(0.0001f))
        gain.value = decibels.coerceIn(gain.minimum, gain.maximum)
    }

    private fun closeLine() {
        line?.let {
            it.stop()
            it.flush()
            it.close()
        }
        line = null
    }
}
