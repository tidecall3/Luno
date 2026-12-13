package com.ljyh.mei.playback

import kotlinx.coroutines.flow.MutableStateFlow

object VocalReductionController {
    val vocalLevel = MutableStateFlow(1f)
    val showQuickControls = MutableStateFlow(false)

    @Volatile
    var onChanged: ((Float) -> Unit)? = null

    fun setLevel(level: Float) {
        val clamped = level.coerceIn(0f, 1f)
        vocalLevel.value = clamped
        onChanged?.invoke(clamped)
    }
}
