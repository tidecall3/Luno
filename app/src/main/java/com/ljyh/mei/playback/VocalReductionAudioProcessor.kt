package com.ljyh.mei.playback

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
        set(value) {
            field = value.coerceIn(0f, 1f)
        }

    @Volatile
    var bypassed: Boolean = false

    override fun onConfigure(inputAudioFormat: AudioFormat): AudioFormat {
        val supportedEncoding =
            inputAudioFormat.encoding == C.ENCODING_PCM_16BIT ||
            inputAudioFormat.encoding == C.ENCODING_PCM_FLOAT
        return if (supportedEncoding && inputAudioFormat.channelCount == 2) {
            inputAudioFormat
        } else {
            AudioFormat.NOT_SET
        }
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining == 0) return

        val outputBuffer = replaceOutputBuffer(remaining)
        val level = vocalLevel
        if (bypassed || level >= 0.99f) {
            outputBuffer.put(inputBuffer)
            outputBuffer.flip()
            return
        }

        // 用平方曲线让中后段人声衰减更明显
        val midGain = level * level

        if (inputAudioFormat.encoding == C.ENCODING_PCM_FLOAT) {
            while (inputBuffer.remaining() >= 8) {
                val left = inputBuffer.float
                val right = inputBuffer.float
                val mid = (left + right) * 0.5f
                val side = (left - right) * 0.5f
                val newMid = mid * midGain
                outputBuffer.putFloat((newMid + side).coerceIn(-1f, 1f))
                outputBuffer.putFloat((newMid - side).coerceIn(-1f, 1f))
            }
        } else {
            while (inputBuffer.remaining() >= 4) {
                val left = inputBuffer.short.toFloat()
                val right = inputBuffer.short.toFloat()
                val mid = (left + right) * 0.5f
                val side = (left - right) * 0.5f
                val newMid = mid * midGain
                val outL = (newMid + side).roundToInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                val outR = (newMid - side).roundToInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                outputBuffer.putShort(outL)
                outputBuffer.putShort(outR)
            }
        }
        outputBuffer.flip()
    }
}
