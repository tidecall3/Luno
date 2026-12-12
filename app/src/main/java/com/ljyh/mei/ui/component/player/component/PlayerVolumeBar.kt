package com.ljyh.mei.ui.component.player.component

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeMute
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlin.math.roundToInt

@Composable
internal fun PlayerVolumeBar(
    visible: Boolean,
    modifier: Modifier = Modifier,
    activeColor: Color = Color.White,
    trackColor: Color = Color.White.copy(alpha = 0.25f),
) {
    if (!visible) return

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    val minVolume = remember(audioManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            audioManager.getStreamMinVolume(AudioManager.STREAM_MUSIC)
        } else 0
    }
    val maxVolume = remember(audioManager) {
        audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    }

    var sliderFraction by remember {
        mutableFloatStateOf(
            ((audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) - minVolume).toFloat() /
                (maxVolume - minVolume)).coerceIn(0f, 1f)
        )
    }
    var isDragging by remember { mutableStateOf(false) }
    var lastAppliedStep by remember {
        mutableIntStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC))
    }

    DisposableEffect(context, audioManager) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (isDragging) return
                val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                lastAppliedStep = current
                sliderFraction = ((current - minVolume).toFloat() / (maxVolume - minVolume))
                    .coerceIn(0f, 1f)
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter("android.media.VOLUME_CHANGED_ACTION"),
            ContextCompat.RECEIVER_EXPORTED,
        )
        onDispose { context.unregisterReceiver(receiver) }
    }

    fun applyFraction(fraction: Float, withHaptic: Boolean = true) {
        val clamped = fraction.coerceIn(0f, 1f)
        sliderFraction = clamped
        val targetStep = (minVolume + (maxVolume - minVolume) * clamped)
            .roundToInt()
            .coerceIn(minVolume, maxVolume)
        if (targetStep != lastAppliedStep) {
            lastAppliedStep = targetStep
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetStep, 0)
            if (withHaptic) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }

    val trackHeight by animateDpAsState(
        targetValue = if (isDragging) 10.5.dp else 7.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "volume_track_height",
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isDragging) 1.25f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "volume_icon_scale",
    )
    val currentActiveColor by animateColorAsState(
        targetValue = if (isDragging) activeColor else activeColor.copy(alpha = 0.85f),
        label = "volume_active_color",
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeMute,
            contentDescription = null,
            tint = activeColor.copy(alpha = if (isDragging) 0.9f else 0.65f),
            modifier = Modifier
                .size(20.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { applyFraction(0f) },
        )

        var barWidthPx by remember { mutableFloatStateOf(1f) }
        Box(
            modifier = Modifier
                .weight(1f)
                .height(28.dp)
                .onSizeChanged { barWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(minVolume, maxVolume) {
                    detectTapGestures { offset ->
                        applyFraction(offset.x / barWidthPx)
                    }
                }
                .pointerInput(minVolume, maxVolume) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            applyFraction(offset.x / barWidthPx, withHaptic = false)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            applyFraction(change.position.x / barWidthPx)
                        },
                        onDragEnd = { isDragging = false },
                        onDragCancel = { isDragging = false },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(trackHeight)
                    .clip(CircleShape)
                    .background(trackColor),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(sliderFraction)
                        .fillMaxHeight()
                        .background(currentActiveColor),
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = null,
            tint = activeColor.copy(alpha = if (isDragging) 0.9f else 0.65f),
            modifier = Modifier
                .size(20.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { applyFraction(1f) },
        )
    }
}
