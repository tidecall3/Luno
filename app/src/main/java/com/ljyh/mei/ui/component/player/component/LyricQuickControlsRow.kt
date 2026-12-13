package com.ljyh.mei.ui.component.player.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    var showTranslateMenu by remember { mutableStateOf(false) }
    var vocalExpanded by remember { mutableStateOf(false) }

    val capsuleHeight by animateDpAsState(
        targetValue = if (vocalExpanded) 118.dp else 36.dp,
        animationSpec = tween(durationMillis = 180),
        label = "vocalCapsuleHeight",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        // 左侧：A/文 翻译与音译弹出菜单
        Box {
            val active = translationEnabled || romanizationEnabled
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (active) Color.White.copy(alpha = 0.88f)
                        else Color.White.copy(alpha = 0.16f)
                    )
                    .clickable { showTranslateMenu = true },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "译",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (active) Color(0xFF1A1A1A) else Color.White.copy(alpha = 0.9f),
                )
            }

            DropdownMenu(
                expanded = showTranslateMenu,
                onDismissRequest = { showTranslateMenu = false },
            ) {
                DropdownMenuItem(
                    text = { Text("显示翻译") },
                    trailingIcon = {
                        Checkbox(
                            checked = translationEnabled,
                            onCheckedChange = { onTranslationEnabled(it) },
                        )
                    },
                    onClick = { onTranslationEnabled(!translationEnabled) },
                )
                DropdownMenuItem(
                    text = { Text("显示音译 / 罗马音") },
                    trailingIcon = {
                        Checkbox(
                            checked = romanizationEnabled,
                            onCheckedChange = { onRomanizationEnabled(it) },
                        )
                    },
                    onClick = { onRomanizationEnabled(!romanizationEnabled) },
                )
            }
        }

        // 右侧：Apple Music Sing 竖向展开人声消除胶囊滑块
        Box(
            modifier = Modifier
                .width(38.dp)
                .height(capsuleHeight)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.24f))
                .clickable { vocalExpanded = !vocalExpanded }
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "唱",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (vocalExpanded || vocalLevel < 0.99f) Color(0xFF1A1A1A) else Color.White.copy(alpha = 0.9f),
                )
            }
        }
    }
}
