package com.example.playback

import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Pass-through ExoPlayer AudioProcessor that computes real-time normalized energy bands
 * directly from decoded 16-bit PCM audio frames (zero RECORD_AUDIO permission required).
 */
@OptIn(UnstableApi::class)
class LoheAudioLevelProcessor(
    private val barCount: Int = 22,
    private val onLevelsUpdated: (FloatArray) -> Unit
) : BaseAudioProcessor() {

    private val smoothedLevels = FloatArray(barCount)
    private var adaptivePeak = 0.22f
    private var lastEmitElapsedMs = 0L

    override fun onConfigure(inputAudioFormat: AudioFormat): AudioFormat {
        return if (inputAudioFormat.encoding == C.ENCODING_PCM_16BIT) {
            inputAudioFormat
        } else {
            AudioFormat.NOT_SET
        }
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val position = inputBuffer.position()
        val limit = inputBuffer.limit()
        val byteCount = limit - position
        if (byteCount <= 0) return

        // Analyze decoded 16-bit little-endian PCM samples before copying pass-through
        val nowMs = SystemClock.elapsedRealtime()
        if (nowMs - lastEmitElapsedMs >= 40L) {
            lastEmitElapsedMs = nowMs
            analyzePcm16Buffer(inputBuffer, position, byteCount)
        }

        // Unmodified pass-through to AudioTrack
        val out = replaceOutputBuffer(byteCount)
        out.put(inputBuffer)
        out.flip()
    }

    private fun analyzePcm16Buffer(buffer: ByteBuffer, startPos: Int, byteCount: Int) {
        val channels = inputAudioFormat.channelCount.coerceAtLeast(1)
        val frameBytes = channels * 2
        val totalFrames = byteCount / frameBytes
        if (totalFrames < barCount) return

        val framesPerBand = totalFrames / barCount
        var bufferMaxEnergy = 0f
        val rawBands = FloatArray(barCount)

        for (band in 0 until barCount) {
            val bandStartFrame = band * framesPerBand
            val bandEndFrame = if (band == barCount - 1) totalFrames else bandStartFrame + framesPerBand
            var sumSq = 0.0
            var sumDiffSq = 0.0
            var prevSample = 0f
            var count = 0

            val step = ((bandEndFrame - bandStartFrame) / 24).coerceAtLeast(1)
            var frame = bandStartFrame
            while (frame < bandEndFrame) {
                val offset = startPos + frame * frameBytes
                if (offset + 1 >= buffer.limit()) break
                val lo = buffer.get(offset).toInt() and 0xFF
                val hi = buffer.get(offset + 1).toInt()
                val sample = ((hi shl 8) or lo) / 32768f
                sumSq += (sample * sample).toDouble()
                if (count > 0) {
                    val diff = sample - prevSample
                    sumDiffSq += (diff * diff).toDouble()
                }
                prevSample = sample
                count++
                frame += step
            }

            if (count > 0) {
                val rms = sqrt(sumSq / count).toFloat()
                val highFreq = sqrt(sumDiffSq / count).toFloat()
                // Weight lower bars slightly toward body/fundamental and upper bars toward crisp voice transients
                val bandFrac = band.toFloat() / (barCount - 1).coerceAtLeast(1)
                val energy = (rms * (1f - 0.35f * bandFrac) + highFreq * (0.45f * bandFrac))
                rawBands[band] = energy
                if (energy > bufferMaxEnergy) bufferMaxEnergy = energy
            }
        }

        // Adaptive AGC so quiet podcasts and louder podcasts both animate expressively,
        // while true silence drops cleanly near zero.
        adaptivePeak = if (bufferMaxEnergy > adaptivePeak) {
            adaptivePeak * 0.7f + bufferMaxEnergy * 0.3f
        } else {
            (adaptivePeak * 0.96f).coerceAtLeast(0.12f)
        }

        val noiseFloor = 0.008f
        for (i in 0 until barCount) {
            val aboveFloor = (rawBands[i] - noiseFloor).coerceAtLeast(0f)
            val normalized = if (aboveFloor <= 0f) {
                0f
            } else {
                min(1f, (aboveFloor / (adaptivePeak.coerceAtLeast(0.08f))) * 1.15f)
            }
            val prev = smoothedLevels[i]
            val alpha = if (normalized > prev) 0.58f else 0.28f
            smoothedLevels[i] = (prev + (normalized - prev) * alpha).coerceIn(0f, 1f)
        }

        onLevelsUpdated(smoothedLevels.copyOf())
    }

    fun resetLevels() {
        smoothedLevels.fill(0f)
        onLevelsUpdated(FloatArray(barCount))
    }

    override fun onFlush() {
        resetLevels()
    }

    override fun onReset() {
        resetLevels()
    }
}
