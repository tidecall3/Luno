package com.ljyh.mei.ui.component.player.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ljyh.mei.constants.LyricRomanizationEnabledKey
import com.ljyh.mei.constants.LyricTranslationEnabledKey
import com.ljyh.mei.playback.VocalReductionController
import com.ljyh.mei.utils.rememberPreference
import io.github.neoruaa.glasmio.ui.GlasmioMenu
import io.github.neoruaa.glasmio.ui.GlasmioMenuItem
import kotlin.math.abs

@Composable
fun LyricQuickControlsRow(
    modifier: Modifier = Modifier,
    viewportBounds: Rect? = null,
) {
    val (translationEnabled, onTranslationEnabled) = rememberPreference(LyricTranslationEnabledKey, true)
    val (romanizationEnabled, onRomanizationEnabled) = rememberPreference(LyricRomanizationEnabledKey, false)
    val vocalLevel by VocalReductionController.vocalLevel.collectAsState()
    val showQuickControls by VocalReductionController.showQuickControls.collectAsState()
    if (!showQuickControls) return

    val density = LocalDensity.current
    var expanded by remember { mutableStateOf(false) }
    var vocalExpanded by remember { mutableStateOf(false) }

    val capsuleHeight by animateDpAsState(
        targetValue = if (vocalExpanded) 124.dp else 34.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "vocalCapsuleHeight",
    )
    val capsuleWidth by animateDpAsState(
        targetValue = if (vocalExpanded) 42.dp else 34.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "vocalCapsuleWidth",
    )
    val capsuleCorner by animateDpAsState(
        targetValue = if (vocalExpanded) 18.dp else 10.dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 460f),
        label = "vocalCapsuleCorner",
    )
    val capsuleScale by animateFloatAsState(
        targetValue = if (vocalExpanded) 1.05f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "vocalCapsuleScale",
    )
    val fillFraction by animateFloatAsState(
        targetValue = vocalLevel.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 620f),
        label = "vocalFill",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        // 左侧：柔和圆角小方形 A/文 图标 + App 原生 Glasmio 液态玻璃弹出菜单
        GlasmioMenu(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            onClosed = { },
            itemCount = 2,
            fullScreen = true,
            centerHorizontally = false,
            expandFromAnchor = Alignment.Start,
            viewportBounds = viewportBounds,
            anchorEnabled = true,
            anchor = { onClick ->
                val active = translationEnabled || romanizationEnabled
                val iconTint = if (active) Color(0xFF1F1F24) else Color.White.copy(alpha = 0.92f)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (active) Color.White.copy(alpha = 0.85f)
                            else Color.White.copy(alpha = 0.16f)
                        )
                        .border(
                            width = 0.6.dp,
                            color = Color.White.copy(alpha = if (active) 0.55f else 0.24f),
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable(
                            interactionSource = null,
                            indication = null,
                            role = Role.Button,
                            onClick = onClick,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    TranslateBubbleIcon(tint = iconTint)
                }
            },
        ) { childBackdrop, close ->
            GlasmioMenuItem(
                title = "显示翻译",
                onClick = {
                    onTranslationEnabled(!translationEnabled)
                    close()
                },
                checked = translationEnabled,
                backdrop = childBackdrop,
            )
            GlasmioMenuItem(
                title = "显示音译 / 罗马音",
                onClick = {
                    onRomanizationEnabled(!romanizationEnabled)
                    close()
                },
                checked = romanizationEnabled,
                backdrop = childBackdrop,
            )
        }

        // 右侧：按住展开的动效液态玻璃竖向胶囊滑块（松手自动收回）
        val shape = RoundedCornerShape(capsuleCorner)
        Box(
            modifier = Modifier
                .width(capsuleWidth)
                .height(capsuleHeight)
                .graphicsLayer {
                    scaleX = capsuleScale
                    scaleY = capsuleScale
                    transformOrigin = TransformOrigin(0.5f, 1f)
                }
                .then(
                    if (vocalExpanded) Modifier.shadow(16.dp, shape, ambientColor = Color.Black.copy(alpha = 0.28f))
                    else Modifier
                )
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = if (vocalExpanded) listOf(
                            Color.White.copy(alpha = 0.34f),
                            Color(0xFF20242D).copy(alpha = 0.38f),
                            Color.White.copy(alpha = 0.22f),
                        ) else listOf(
                            Color.White.copy(alpha = 0.20f),
                            Color.White.copy(alpha = 0.14f),
                        )
                    )
                )
                .border(
                    width = if (vocalExpanded) 1.dp else 0.6.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (vocalExpanded) 0.72f else 0.30f),
                            Color.White.copy(alpha = 0.18f),
                            Color.White.copy(alpha = if (vocalExpanded) 0.42f else 0.24f),
                        )
                    ),
                    shape = shape,
                )
                .pointerInput(Unit) {
                    val dragRangePx = with(density) { 112.dp.toPx() }
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        vocalExpanded = true
                        val startY = down.position.y
                        val startLevel = VocalReductionController.vocalLevel.value
                        var isDragging = false
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                vocalExpanded = false
                                break
                            }
                            val dy = startY - change.position.y
                            if (abs(dy) > 4f || isDragging) {
                                isDragging = true
                                change.consume()
                                VocalReductionController.setLevel((startLevel + dy / dragRangePx).coerceIn(0f, 1f))
                            }
                        }
                    }
                },
            contentAlignment = Alignment.BottomCenter,
        ) {
            if (vocalExpanded) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(fillFraction)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.96f),
                                    Color.White.copy(alpha = 0.80f),
                                )
                            )
                        ),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                contentAlignment = Alignment.Center,
            ) {
                val micTint = if (vocalExpanded && fillFraction > 0.2f || vocalLevel < 0.99f) Color(0xFF1F1F24) else Color.White.copy(alpha = 0.92f)
                SingMicIcon(tint = micTint)
            }
        }
    }
}

@Composable
private fun TranslateBubbleIcon(tint: Color) {
    Box(modifier = Modifier.size(20.dp)) {
        Box(
            modifier = Modifier
                .offset(x = 0.dp, y = 0.dp)
                .size(width = 12.dp, height = 11.dp)
                .clip(RoundedCornerShape(3.5.dp))
                .background(Color.Transparent)
                .border(1.25.dp, tint, RoundedCornerShape(3.5.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text("A", fontSize = 6.8.sp, fontWeight = FontWeight.Bold, color = tint, lineHeight = 7.sp)
        }
        Box(
            modifier = Modifier
                .offset(x = 7.dp, y = 7.dp)
                .size(width = 12.5.dp, height = 11.5.dp)
                .clip(RoundedCornerShape(3.5.dp))
                .background(tint),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "文",
                fontSize = 6.8.sp,
                fontWeight = FontWeight.Bold,
                color = if (tint.red < 0.3f) Color.White else Color(0xFF202024),
                lineHeight = 7.sp,
            )
        }
    }
}

@Composable
private fun SingMicIcon(tint: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        rotate(degrees = 38f, pivot = center) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.36f, h * 0.14f),
                size = Size(w * 0.28f, h * 0.34f),
                cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
            )
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.43f, h * 0.50f),
                size = Size(w * 0.14f, h * 0.32f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            )
        }
        drawSparkle(tint, Offset(size.width * 0.24f, size.height * 0.30f), size.width * 0.12f)
        drawSparkle(tint, Offset(size.width * 0.74f, size.height * 0.70f), size.width * 0.10f)
    }
}

private fun DrawScope.drawSparkle(color: Color, center: Offset, radius: Float) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticBezierTo(center.x, center.y, center.x + radius, center.y)
        quadraticBezierTo(center.x, center.y, center.x, center.y + radius)
        quadraticBezierTo(center.x, center.y, center.x - radius, center.y)
        quadraticBezierTo(center.x, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path, color = color)
}
