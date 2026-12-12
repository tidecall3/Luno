package com.ljyh.mei.playback

import android.animation.Animator
import android.animation.ValueAnimator
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import androidx.media3.common.Player
import kotlin.math.abs

class AudioPlayer(
    private val player: Player,
    private val shouldSuppressVolumeWrites: () -> Boolean = { false }
) {
    private var volume = player.volume
    private var released = false
    private var pauseAnimationCancelled = false
    private var startAnimationCancelled = false
    private var pauseCompleteCallback: (() -> Unit)? = null
    private var isPauseSmoothing = false
    private var isStartSmoothing = false

    var leftChannel: Float = 1F
    var rightChannel: Float = 1F

    var volumeSmoothDuration: Long = 550L
        set(value) {
            pauseSmoothValueAnimator.duration = value
            startSmoothValueAnimator.duration = value
            field = value
        }

    private val pauseSmoothValueAnimator = ValueAnimator.ofFloat(1F, 0F).apply {
        duration = volumeSmoothDuration
        interpolator = DecelerateInterpolator(1.2f)
        addUpdateListener {
            volume = it.animatedValue as Float
            try { setExoPlayerVolume(volume) } catch (_: Exception) { it.cancel() }
        }
        addListener(object : Animator.AnimatorListener {
            override fun onAnimationStart(a: Animator) { pauseAnimationCancelled = false }
            override fun onAnimationEnd(a: Animator) {
                isPauseSmoothing = false
                val cb = pauseCompleteCallback
                pauseCompleteCallback = null
                if (!pauseAnimationCancelled) {
                    setExoPlayerVolume(0F)
                    cb?.invoke()
                }
            }
            override fun onAnimationCancel(a: Animator) {
                pauseAnimationCancelled = true
                pauseCompleteCallback = null
                isPauseSmoothing = false
            }
            override fun onAnimationRepeat(a: Animator) {}
        })
    }

    private val startSmoothValueAnimator = ValueAnimator.ofFloat(0F, 1F).apply {
        duration = volumeSmoothDuration
        interpolator = AccelerateInterpolator(1.2f)
        addUpdateListener {
            volume = it.animatedValue as Float
            try { setExoPlayerVolume(volume) } catch (_: Exception) { it.cancel() }
        }
        addListener(object : Animator.AnimatorListener {
            override fun onAnimationStart(a: Animator) { startAnimationCancelled = false }
            override fun onAnimationEnd(a: Animator) {
                if (!startAnimationCancelled) setExoPlayerVolume(1F)
                isStartSmoothing = false
            }
            override fun onAnimationCancel(a: Animator) {
                startAnimationCancelled = true
                isStartSmoothing = false
            }
            override fun onAnimationRepeat(a: Animator) {}
        })
    }

    private fun setExoPlayerVolume(v: Float) {
        if (!released && !shouldSuppressVolumeWrites()) player.volume = v
    }

    fun isPlaying(): Boolean = !released && !isPauseSmoothing && (isStartSmoothing || player.isPlaying)
    fun isFadeActive(): Boolean = isPauseSmoothing || isStartSmoothing
    fun isPauseSmoothing(): Boolean = isPauseSmoothing

    fun pauseSmooth(onComplete: (() -> Unit)? = null) {
        if (released) return
        val cur = player.volume
        startSmoothValueAnimator.cancel()
        pauseSmoothValueAnimator.cancel()
        pauseAnimationCancelled = false
        pauseCompleteCallback = onComplete
        val (s, t) = audioVolumeAnimationRange(cur, 0F)
        if (!audioVolumeAnimationNeeded(s, t)) {
            setExoPlayerVolume(t)
            isPauseSmoothing = false
            pauseCompleteCallback = null
            onComplete?.invoke()
            return
        }
        pauseSmoothValueAnimator.setFloatValues(s, t)
        isPauseSmoothing = true
        pauseSmoothValueAnimator.start()
    }

    fun startSmooth() {
        if (released) return
        val cur = player.volume
        pauseCompleteCallback = null
        pauseSmoothValueAnimator.cancel()
        startSmoothValueAnimator.cancel()
        startAnimationCancelled = false
        val (s, t) = audioVolumeAnimationRange(cur, 1F)
        if (!audioVolumeAnimationNeeded(s, t)) {
            setExoPlayerVolume(t)
            isStartSmoothing = false
            return
        }
        startSmoothValueAnimator.setFloatValues(s, t)
        isStartSmoothing = true
        startSmoothValueAnimator.start()
    }

    fun setVolume(leftVolume: Float, @Suppress("UNUSED_PARAMETER") rightVolume: Float) {
        volume = leftVolume
        setExoPlayerVolume(leftVolume)
    }

    fun reset() {
        pauseCompleteCallback = null
        pauseSmoothValueAnimator.cancel()
        startSmoothValueAnimator.cancel()
        isPauseSmoothing = false
        isStartSmoothing = false
    }

    fun release() {
        released = true
        reset()
    }
}

internal fun audioVolumeAnimationRange(c: Float, t: Float): Pair<Float, Float> =
    c.coerceIn(0F, 1F) to t.coerceIn(0F, 1F)

internal fun audioVolumeAnimationNeeded(s: Float, t: Float): Boolean =
    abs(s - t) > 0.01F
