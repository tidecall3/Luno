package com.ljyh.mei.ui.component.player.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.ljyh.mei.constants.LyricRomanizationEnabledKey
import com.ljyh.mei.constants.LyricTranslationEnabledKey
import com.ljyh.mei.playback.VocalReductionController
import com.ljyh.mei.utils.rememberPreference

@Composable
fun LyricQuickControlsRow(
    modifier: Modifier = Modifier,
) {
    val (translationEnabled, onTranslationEnabled) = rememberPreference(LyricTranslationEnabledKey, true)
    val (romanizationEnabled, onRomanizationEnabled) = rememberPreference(LyricRomanizationEnabledKey, false)
    val vocalLevel by VocalReductionController.vocalLevel.collectAsState()
    val density = LocalDensity.current

    var showTranslateMenu by remember { mutableStateOf(false) }
    var vocalExpanded by remember { mutableStateOf(false) }

    val capsuleHeight by animateDpAsState(
        targetValue = if (vocalExpanded) 118.dp else 36.dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 460f),
        label = "vocalCapsuleHeight",
    )

    val popupScale by animateFloatAsState(
        targetValue = if (showTranslateMenu) 1f else 0.72f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f),
        label = "popupScale",
    )
    val popupAlpha by animateFloatAsState(
        targetValue = if (showTranslateMenu) 1f else 0f,
        animationSpec = tween(durationMillis = if (showTranslateMenu) 160 else 100),
        label = "popupAlpha",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        // 左侧：A/文 重叠气泡图标 + 液态玻璃弹出面板
        Box {
            val active = translationEnabled || romanizationEnabled
            val iconTint = if (active) Color(0xFF1F1F24) else Color.White.copy(alpha = 0.92f)

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (active) Color.White.copy(alpha = 0.88f)
                        else Color.White.copy(alpha = 0.16f)
                    )
                    .border(
                        width = 0.6.dp,
                        color = Color.White.copy(alpha = if (active) 0.55f else 0.22f),
                        shape = RoundedCornerShape(10.dp),
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { showTranslateMenu = !showTranslateMenu },
                contentAlignment = Alignment.Center,
            ) {
                TranslateBubbleIcon(tint = iconTint)
            }

            if (showTranslateMenu || popupAlpha > 0.02f) {
                val popupOffsetY = -with(density) { 46.dp.roundToPx() }
                Popup(
                    alignment = Alignment.BottomStart,
                    offset = IntOffset(0, popupOffsetY),
                    onDismissRequest = { showTranslateMenu = false },
                ) {
                    val glassShape = RoundedCornerShape(20.dp)
                    Column(
                        modifier = Modifier
                            .width(196.dp)
                            .graphicsLayer {
                                scaleX = popupScale
                                scaleY = popupScale
                                alpha = popupAlpha
                                transformOrigin = TransformOrigin(0.12f, 1f)
                            }
                            .shadow(18.dp, glassShape, ambientColor = Color.Black.copy(alpha = 0.28f))
                            .clip(glassShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.28f),
                                        Color(0xFF1E222A).copy(alpha = 0.52f),
                                        Color(0xFF16181F).copy(alpha = 0.62f),
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.62f),
                                        Color.White.copy(alpha = 0.16f),
                                        Color.White.copy(alpha = 0.26f),
                                    )
                                ),
                                shape = glassShape,
                            )
                            .padding(vertical = 8.dp, horizontal = 6.dp),
                    ) {
                        GlassToggleRow(
                            title = "显示翻译",
                            checked = translationEnabled,
                            onClick = { onTranslationEnabled(!translationEnabled) },
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .height(0.5.dp)
                                .background(Color.White.copy(alpha = 0.16f))
                        )
                        GlassToggleRow(
                            title = "显示音译 / 罗马音",
                            checked = romanizationEnabled,
                            onClick = { onRomanizationEnabled(!romanizationEnabled) },
                        )
                    }
                }
            }
        }

        // 右侧：🎤✨ 带星光麦克风 + Apple Music Sing 竖向展开胶囊滑块
        Box(
            modifier = Modifier
                .width(38.dp)
                .height(capsuleHeight)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.24f))
                .border(
                    width = 0.6.dp,
                    color = Color.White.copy(alpha = 0.26f),
                    shape = RoundedCornerShape(12.dp),
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { vocalExpanded = !vocalExpanded }
                .pointerInput(vocalExpanded) {
                    if (!vocalExpanded) return@pointerInput
                    detectVerticalDragGestures { _, dragAmount ->
                        val delta = -dragAmount / size.height.toFloat()
                        VocalReductionController.setLevel(VocalReductionController.vocalLevel.value + delta)
                    }
                },
            contentAlignment = Alignment.BottomCenter,
        ) {
            if (vocalExpanded) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(vocalLevel.coerceIn(0f, 1f))
                        .background(Color.White.copy(alpha = 0.92f)),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp),
                contentAlignment = Alignment.Center,
            ) {
                val micTint = if (vocalExpanded || vocalLevel < 0.99f) Color(0xFF1F1F24) else Color.White.copy(alpha = 0.92f)
                SingMicIcon(tint = micTint)
            }
        }
    }
}

@Composable
private fun GlassToggleRow(
    title: String,
    checked: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (checked) Color.White.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.95f),
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(if (checked) Color.White.copy(alpha = 0.94f) else Color.White.copy(alpha = 0.12f))
                .border(
                    width = 1.dp,
                    color = if (checked) Color.White else Color.White.copy(alpha = 0.35f),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Canvas(modifier = Modifier.size(10.dp)) {
                    val p = Path().apply {
                        moveTo(size.width * 0.18f, size.height * 0.52f)
                        lineTo(size.width * 0.42f, size.height * 0.76f)
                        lineTo(size.width * 0.84f, size.height * 0.24f)
                    }
                    drawPath(p, color = Color(0xFF1F1F24), style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
                }
            }
        }
    }
}

@Composable
private fun TranslateBubbleIcon(tint: Color) {
    Box(modifier = Modifier.size(22.dp)) {
        // 左上气泡
        Box(
            modifier = Modifier
                .offset(x = 0.dp, y = 0.dp)
                .size(width = 13.dp, height = 12.dp)
                .clip(RoundedCornerShape(3.5.dp))
                .background(Color.Transparent)
                .border(1.3.dp, tint, RoundedCornerShape(3.5.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "A",
                fontSize = 7.5.sp,
                fontWeight = FontWeight.Bold,
                color = tint,
                lineHeight = 8.sp,
            )
        }
        // 右下气泡
        Box(
            modifier = Modifier
                .offset(x = 8.dp, y = 8.dp)
                .size(width = 13.5.dp, height = 12.5.dp)
                .clip(RoundedCornerShape(3.5.dp))
                .background(tint),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "文",
                fontSize = 7.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (tint.red < 0.3f) Color.White else Color(0xFF202024),
                lineHeight = 8.sp,
            )
        }
    }
}

@Composable
private fun SingMicIcon(tint: Color) {
    Canvas(modifier = Modifier.size(22.dp)) {
        rotate(degrees = 38f, pivot = center) {
            val w = size.width
            val h = size.height
            // 麦克风头（胶囊）
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.36f, h * 0.14f),
                size = Size(w * 0.28f, h * 0.34f),
                cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
            )
            // 麦克风手柄
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.43f, h * 0.50f),
                size = Size(w * 0.14f, h * 0.32f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            )
        }
        // 左上四角星光
        drawSparkle(tint, Offset(size.width * 0.24f, size.height * 0.30f), size.width * 0.12f)
        // 右下四角星光
        drawSparkle(tint, Offset(size.width * 0.74f, size.height * 0.70f), size.width * 0.10f)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkle(
    color: Color,
    center: Offset,
    radius: Float,
) {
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
