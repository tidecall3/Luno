package com.ljyh.mei.playback

import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import kotlin.math.roundToInt

@OptIn(UnstableApi::class)
class VocalReductionAudioProcessor : BaseAudioProcessor() {

    @Volatile
    var vocalLevel: Float = 1f
        set(value) { field = value.coerceIn(0f, 1f) }

    @Volatile
    var bypassed: Boolean = false

    private var smoothedMidGain = 1f

    override fun onConfigure(inputAudioFormat: AudioFormat): AudioFormat {
        val supported = inputAudioFormat.encoding == C.ENCODING_PCM_16BIT ||
            inputAudioFormat.encoding == C.ENCODING_PCM_FLOAT ||
            inputAudioFormat.encoding == C.ENCODING_PCM_32BIT
        Log.d("VocalReduction", "onConfigure encoding=${inputAudioFormat.encoding} ch=${inputAudioFormat.channelCount} sr=${inputAudioFormat.sampleRate} supported=$supported")
        return if (supported && inputAudioFormat.channelCount == 2) inputAudioFormat else AudioFormat.NOT_SET
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining == 0) return
        val out = replaceOutputBuffer(remaining)
        val level = VocalReductionController.vocalLevel.value
        val targetMidGain = if (bypassed) 1f else level * level

        if (bypassed || (level >= 0.995f && smoothedMidGain >= 0.995f)) {
            smoothedMidGain = 1f
            out.put(inputBuffer)
            out.flip()
            return
        }

        val coeff = 0.008f
        when (inputAudioFormat.encoding) {
            C.ENCODING_PCM_FLOAT -> {
                while (inputBuffer.remaining() >= 8) {
                    smoothedMidGain += (targetMidGain - smoothedMidGain) * coeff
                    val l = inputBuffer.float; val r = inputBuffer.float
                    val mid = (l + r) * 0.5f * smoothedMidGain; val side = (l - r) * 0.5f
                    out.putFloat((mid + side).coerceIn(-1f, 1f))
                    out.putFloat((mid - side).coerceIn(-1f, 1f))
                }
            }
            C.ENCODING_PCM_32BIT -> {
                while (inputBuffer.remaining() >= 8) {
                    smoothedMidGain += (targetMidGain - smoothedMidGain) * coeff
                    val l = inputBuffer.int.toDouble(); val r = inputBuffer.int.toDouble()
                    val mid = (l + r) * 0.5 * smoothedMidGain; val side = (l - r) * 0.5
                    out.putInt((mid + side).coerceIn(Int.MIN_VALUE.toDouble(), Int.MAX_VALUE.toDouble()).toInt())
                    out.putInt((mid - side).coerceIn(Int.MIN_VALUE.toDouble(), Int.MAX_VALUE.toDouble()).toInt())
                }
            }
            else -> {
                while (inputBuffer.remaining() >= 4) {
                    smoothedMidGain += (targetMidGain - smoothedMidGain) * coeff
                    val l = inputBuffer.short.toFloat(); val r = inputBuffer.short.toFloat()
                    val mid = (l + r) * 0.5f * smoothedMidGain; val side = (l - r) * 0.5f
                    out.putShort((mid + side).roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort())
                    out.putShort((mid - side).roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort())
                }
            }
        }
        out.flip()
    }
}
