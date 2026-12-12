package com.ljyh.mei.ui.screen.setting

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.capsule.ContinuousRoundedRectangle
import com.ljyh.mei.R
import com.ljyh.mei.constants.DynamicCoverEnabledKey
import com.ljyh.mei.constants.DynamicCoverOnCellularKey
import com.ljyh.mei.constants.LyricsPageLayout
import com.ljyh.mei.constants.LyricsPageLayoutKey
import com.ljyh.mei.constants.PlayerBgEffect
import com.ljyh.mei.constants.PlayerBgEffectKey
import com.ljyh.mei.constants.PlayerCoverStyle
import com.ljyh.mei.constants.PlayerCoverStyleKey
import com.ljyh.mei.constants.PlayerHideStatusBarKey
import com.ljyh.mei.constants.PlayerShowBluetoothDeviceKey
import com.ljyh.mei.constants.PlayerShowChorusMarkerKey
import com.ljyh.mei.constants.PlayerShowVolumeSliderKey
import com.ljyh.mei.ui.component.MeiloXSwitch
import com.ljyh.mei.ui.component.globalProfileHeaderAction
import com.ljyh.mei.ui.local.LocalPlayerAwareWindowInsets
import com.ljyh.mei.ui.navigation.MeiloXPinnedListPage
import com.ljyh.mei.utils.rememberEnumPreference
import com.ljyh.mei.utils.rememberPreference
import io.github.neoruaa.glasmio.core.IosTypography
import io.github.neoruaa.glasmio.core.LocalGlassColors
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.ui.GlasmioListRow

@Composable
fun PlayerPlaybackSettings() {
    val insets = LocalPlayerAwareWindowInsets.current.asPaddingValues()

    val (coverStyle, setCoverStyle) = rememberEnumPreference(PlayerCoverStyleKey, PlayerCoverStyle.Card)
    val (dynamicCover, setDynamicCover) = rememberPreference(DynamicCoverEnabledKey, true)
    val (dynamicCoverCellular, setDynamicCoverCellular) = rememberPreference(DynamicCoverOnCellularKey, false)
    val (bgEffect, setBgEffect) = rememberEnumPreference(PlayerBgEffectKey, PlayerBgEffect.FluidMesh)
    val (lyricsLayout, setLyricsLayout) = rememberEnumPreference(LyricsPageLayoutKey, LyricsPageLayout.ClassicTop)
    val (showVolume, setShowVolume) = rememberPreference(PlayerShowVolumeSliderKey, true)
    val (showChorus, setShowChorus) = rememberPreference(PlayerShowChorusMarkerKey, true)
    val (hideStatusBar, setHideStatusBar) = rememberPreference(PlayerHideStatusBarKey, false)
    val (showBluetooth, setShowBluetooth) = rememberPreference(PlayerShowBluetoothDeviceKey, true)

    MeiloXPinnedListPage(
        title = stringResource(R.string.settings_player_playback),
        bottomPadding = insets.calculateBottomPadding(),
        actions = { listOf(globalProfileHeaderAction()) },
    ) {
        // 1. 封面
        item {
            SettingsGroup(stringResource(R.string.player_playback_section_cover)) {
                CoverStylePickerRow(
                    selected = coverStyle,
                    onSelected = setCoverStyle,
                )
                PlaybackToggleRow(
                    title = stringResource(R.string.player_playback_dynamic_cover),
                    checked = dynamicCover,
                    onCheckedChange = setDynamicCover,
                    showTopSeparator = true,
                )
                AnimatedVisibility(
                    visible = dynamicCover,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    PlaybackToggleRow(
                        title = stringResource(R.string.player_playback_dynamic_cover_cellular),
                        checked = dynamicCoverCellular,
                        onCheckedChange = setDynamicCoverCellular,
                        showTopSeparator = true,
                    )
                }
            }
        }

        // 2. 背景
        item {
            SettingsGroup(stringResource(R.string.player_playback_section_background)) {
                BackgroundEffectSegmentedRow(
                    selected = bgEffect,
                    onSelected = setBgEffect,
                )
            }
        }

        // 3. 歌词页排版
        item {
            SettingsGroup(stringResource(R.string.player_playback_section_lyric_layout)) {
                LyricsLayoutPickerRow(
                    selected = lyricsLayout,
                    onSelected = setLyricsLayout,
                )
            }
        }

        // 4. 界面元素
        item {
            SettingsGroup(stringResource(R.string.player_playback_section_elements)) {
                PlaybackToggleRow(
                    title = stringResource(R.string.player_playback_show_volume),
                    checked = showVolume,
                    onCheckedChange = setShowVolume,
                    showTopSeparator = false,
                )
                PlaybackToggleRow(
                    title = stringResource(R.string.player_playback_show_chorus),
                    checked = showChorus,
                    onCheckedChange = setShowChorus,
                    showTopSeparator = true,
                )
                PlaybackToggleRow(
                    title = stringResource(R.string.player_playback_hide_status_bar),
                    checked = hideStatusBar,
                    onCheckedChange = setHideStatusBar,
                    showTopSeparator = true,
                )
                PlaybackToggleRow(
                    title = stringResource(R.string.player_playback_show_bluetooth),
                    checked = showBluetooth,
                    onCheckedChange = setShowBluetooth,
                    showTopSeparator = true,
                )
            }
        }
    }
}

@Composable
private fun PlaybackToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    showTopSeparator: Boolean,
) {
    GlasmioListRow(
        title = title,
        showTopSeparator = showTopSeparator,
        trailing = {
            MeiloXSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
            )
        },
        onClick = { onCheckedChange(!checked) },
    )
}

@Composable
private fun CoverStylePickerRow(
    selected: PlayerCoverStyle,
    onSelected: (PlayerCoverStyle) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 14.dp, start = 12.dp, end = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterHorizontally),
    ) {
        CoverStyleOptionCard(
            selected = selected == PlayerCoverStyle.Card,
            style = PlayerCoverStyle.Card,
            label = stringResource(R.string.player_playback_cover_card),
            onSelect = {
                if (selected != PlayerCoverStyle.Card) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelected(PlayerCoverStyle.Card)
                }
            },
        )
        CoverStyleOptionCard(
            selected = selected == PlayerCoverStyle.Fullscreen,
            style = PlayerCoverStyle.Fullscreen,
            label = stringResource(R.string.player_playback_cover_fullscreen),
            onSelect = {
                if (selected != PlayerCoverStyle.Fullscreen) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelected(PlayerCoverStyle.Fullscreen)
                }
            },
        )
    }
}

@Composable
private fun CoverStyleOptionCard(
    selected: Boolean,
    style: PlayerCoverStyle,
    label: String,
    onSelect: () -> Unit,
) {
    val accent = LocalGlassColors.current.accent
    val onSurface = MaterialTheme.colorScheme.onSurface
    val frameBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    val frameBorderColor by animateColorAsState(
        targetValue = if (selected) accent else onSurface.copy(alpha = 0.14f),
        animationSpec = tween(180),
        label = "coverStyleBorder",
    )
    val frameShape = remember { ContinuousRoundedRectangle(14.dp) }
    val playTriangle = remember { Path() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            role = Role.RadioButton,
            onClick = onSelect,
        ),
    ) {
        Box(
            modifier = Modifier
                .width(64.dp)
                .height(112.dp)
                .clip(frameShape)
                .background(frameBg)
                .border(if (selected) 1.5.dp else 0.75.dp, frameBorderColor, frameShape),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val padX = w * 0.14f
                val innerW = w - padX * 2f
                val lineColor = onSurface.copy(alpha = 0.55f)
                val faintColor = onSurface.copy(alpha = 0.24f)

                when (style) {
                    PlayerCoverStyle.Card -> {
                        val coverSize = innerW
                        drawRoundRect(
                            color = accent.copy(alpha = 0.80f),
                            topLeft = Offset(padX, h * 0.11f),
                            size = Size(coverSize, coverSize),
                            cornerRadius = CornerRadius(w * 0.08f),
                        )
                    }
                    PlayerCoverStyle.Fullscreen -> {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(accent.copy(alpha = 0.85f), Color.Transparent),
                                startY = 0f,
                                endY = h * 0.65f,
                            ),
                            topLeft = Offset.Zero,
                            size = Size(w, h * 0.65f),
                        )
                    }
                }

                drawRoundRect(
                    color = lineColor,
                    topLeft = Offset(padX, h * 0.63f),
                    size = Size(innerW * 0.72f, h * 0.036f),
                    cornerRadius = CornerRadius(h * 0.018f),
                )
                drawRoundRect(
                    color = faintColor,
                    topLeft = Offset(padX, h * 0.69f),
                    size = Size(innerW * 0.48f, h * 0.028f),
                    cornerRadius = CornerRadius(h * 0.014f),
                )
                drawRoundRect(
                    color = faintColor,
                    topLeft = Offset(padX, h * 0.76f),
                    size = Size(innerW, h * 0.026f),
                    cornerRadius = CornerRadius(h * 0.013f),
                )
                val cx = w * 0.5f
                val cy = h * 0.87f
                val r = w * 0.08f
                playTriangle.rewind()
                playTriangle.moveTo(cx - r * 0.45f, cy - r * 0.65f)
                playTriangle.lineTo(cx + r * 0.75f, cy)
                playTriangle.lineTo(cx - r * 0.45f, cy + r * 0.65f)
                playTriangle.close()
                drawPath(playTriangle, color = lineColor)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(label, fontSize = 14.sp, lineHeight = 16.sp, color = onSurface)
        Spacer(modifier = Modifier.height(8.dp))
        PreviewRadioDot(selected = selected, accent = accent)
    }
}

@Composable
private fun BackgroundEffectSegmentedRow(
    selected: PlayerBgEffect,
    onSelected: (PlayerBgEffect) -> Unit,
) {
    val colors = LocalGlassColors.current
    val haptics = LocalHapticFeedback.current
    val options = listOf(
        PlayerBgEffect.Off to stringResource(R.string.player_playback_bg_off),
        PlayerBgEffect.SlowDrift to stringResource(R.string.player_playback_bg_drift),
        PlayerBgEffect.FluidMesh to stringResource(R.string.player_playback_bg_mesh),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.player_playback_bg_effect),
                style = IosTypography.body.copy(fontWeight = FontWeight.SemiBold),
                color = colors.content,
            )
            Text(
                text = stringResource(R.string.player_playback_bg_effect_desc),
                style = IosTypography.subheadline,
                color = colors.secondaryContent,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ContinuousRoundedRectangle(20.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            options.forEach { (effect, label) ->
                val isSelected = selected == effect
                val pillBg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                    animationSpec = tween(180),
                    label = "bgSegmentPill",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(ContinuousRoundedRectangle(17.dp))
                        .background(pillBg)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            if (!isSelected) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelected(effect)
                            }
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = IosTypography.subheadline.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        color = if (isSelected) colors.content else colors.secondaryContent,
                    )
                }
            }
        }
    }
}

@Composable
private fun LyricsLayoutPickerRow(
    selected: LyricsPageLayout,
    onSelected: (LyricsPageLayout) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 14.dp, start = 12.dp, end = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterHorizontally),
    ) {
        LyricsLayoutOptionCard(
            selected = selected == LyricsPageLayout.ClassicTop,
            layout = LyricsPageLayout.ClassicTop,
            label = stringResource(R.string.player_playback_lyric_top),
            onSelect = {
                if (selected != LyricsPageLayout.ClassicTop) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelected(LyricsPageLayout.ClassicTop)
                }
            },
        )
        LyricsLayoutOptionCard(
            selected = selected == LyricsPageLayout.BottomInfo,
            layout = LyricsPageLayout.BottomInfo,
            label = stringResource(R.string.player_playback_lyric_bottom),
            onSelect = {
                if (selected != LyricsPageLayout.BottomInfo) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelected(LyricsPageLayout.BottomInfo)
                }
            },
        )
    }
}

@Composable
private fun LyricsLayoutOptionCard(
    selected: Boolean,
    layout: LyricsPageLayout,
    label: String,
    onSelect: () -> Unit,
) {
    val accent = LocalGlassColors.current.accent
    val onSurface = MaterialTheme.colorScheme.onSurface
    val frameBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    val frameBorderColor by animateColorAsState(
        targetValue = if (selected) accent else onSurface.copy(alpha = 0.14f),
        animationSpec = tween(180),
        label = "lyricLayoutOptionBorder",
    )
    val frameShape = remember { ContinuousRoundedRectangle(14.dp) }
    val playTriangle = remember { Path() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            role = Role.RadioButton,
            onClick = onSelect,
        ),
    ) {
        Box(
            modifier = Modifier
                .width(64.dp)
                .height(112.dp)
                .clip(frameShape)
                .background(frameBg)
                .border(if (selected) 1.5.dp else 0.75.dp, frameBorderColor, frameShape),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val padX = w * 0.14f
                val innerW = w - padX * 2f
                val primaryLine = onSurface.copy(alpha = 0.55f)
                val faintLine = onSurface.copy(alpha = 0.22f)

                when (layout) {
                    LyricsPageLayout.ClassicTop -> {
                        val coverSide = w * 0.22f
                        val headerTop = h * 0.12f
                        drawRoundRect(
                            color = accent.copy(alpha = 0.80f),
                            topLeft = Offset(padX, headerTop),
                            size = Size(coverSide, coverSide),
                            cornerRadius = CornerRadius(w * 0.04f),
                        )
                        val textX = padX + coverSide + w * 0.07f
                        val textW = (w - padX - textX).coerceAtLeast(0f)
                        drawRoundRect(
                            color = primaryLine,
                            topLeft = Offset(textX, headerTop + coverSide * 0.18f),
                            size = Size(textW * 0.85f, h * 0.032f),
                            cornerRadius = CornerRadius(h * 0.015f),
                        )
                        drawRoundRect(
                            color = faintLine,
                            topLeft = Offset(textX, headerTop + coverSide * 0.60f),
                            size = Size(textW * 0.60f, h * 0.025f),
                            cornerRadius = CornerRadius(h * 0.012f),
                        )
                        val lyricWidths = floatArrayOf(0.84f, 0.66f, 0.74f)
                        lyricWidths.forEachIndexed { idx, frac ->
                            val y = h * (0.33f + idx * 0.095f)
                            drawRoundRect(
                                color = if (idx == 0) primaryLine else faintLine,
                                topLeft = Offset(padX, y),
                                size = Size(innerW * frac, h * 0.042f),
                                cornerRadius = CornerRadius(h * 0.02f),
                            )
                        }
                    }

                    LyricsPageLayout.BottomInfo -> {
                        val lyricWidths = floatArrayOf(0.70f, 0.88f, 0.62f, 0.76f)
                        lyricWidths.forEachIndexed { idx, frac ->
                            val y = h * (0.12f + idx * 0.095f)
                            drawRoundRect(
                                color = if (idx == 1) primaryLine else faintLine,
                                topLeft = Offset(padX, y),
                                size = Size(innerW * frac, h * 0.042f),
                                cornerRadius = CornerRadius(h * 0.02f),
                            )
                        }
                        val coverSide = w * 0.17f
                        val headerTop = h * 0.56f
                        drawRoundRect(
                            color = accent.copy(alpha = 0.80f),
                            topLeft = Offset(padX, headerTop),
                            size = Size(coverSide, coverSide),
                            cornerRadius = CornerRadius(w * 0.038f),
                        )
                        val textX = padX + coverSide + w * 0.07f
                        val textW = (w - padX - textX).coerceAtLeast(0f)
                        drawRoundRect(
                            color = primaryLine,
                            topLeft = Offset(textX, headerTop + coverSide * 0.14f),
                            size = Size(textW * 0.82f, h * 0.030f),
                            cornerRadius = CornerRadius(h * 0.014f),
                        )
                        drawRoundRect(
                            color = faintLine,
                            topLeft = Offset(textX, headerTop + coverSide * 0.58f),
                            size = Size(textW * 0.56f, h * 0.024f),
                            cornerRadius = CornerRadius(h * 0.012f),
                        )
                    }
                }

                drawRoundRect(
                    color = primaryLine.copy(alpha = 0.45f),
                    topLeft = Offset(padX, h * 0.73f),
                    size = Size(innerW, h * 0.03f),
                    cornerRadius = CornerRadius(h * 0.015f),
                )
                val cx = w * 0.5f
                val cy = h * 0.85f
                val r = w * 0.08f
                playTriangle.rewind()
                playTriangle.moveTo(cx - r * 0.45f, cy - r * 0.65f)
                playTriangle.lineTo(cx + r * 0.75f, cy)
                playTriangle.lineTo(cx - r * 0.45f, cy + r * 0.65f)
                playTriangle.close()
                drawPath(playTriangle, color = primaryLine)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(label, fontSize = 14.sp, lineHeight = 16.sp, color = onSurface)
        Spacer(modifier = Modifier.height(8.dp))
        PreviewRadioDot(selected = selected, accent = accent)
    }
}

@Composable
private fun PreviewRadioDot(
    selected: Boolean,
    accent: Color,
) {
    val strokeColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(if (selected) accent else Color.Transparent)
            .border(
                width = if (selected) 0.dp else 1.5.dp,
                color = if (selected) Color.Transparent else strokeColor,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            SfIcon(
                systemName = "checkmark",
                contentDescription = null,
                size = 11.dp,
                tint = Color.White,
            )
        }
    }
}
