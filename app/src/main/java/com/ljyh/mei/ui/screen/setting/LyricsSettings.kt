package com.ljyh.mei.ui.screen.setting

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ljyh.mei.R
import com.ljyh.mei.constants.AccompanimentLyricTextSizeKey
import com.ljyh.mei.constants.BluetoothLyricsEnabledKey
import com.ljyh.mei.constants.FloatingLyricsFontScaleKey
import com.ljyh.mei.constants.FloatingLyricsNextLineKey
import com.ljyh.mei.constants.FloatingLyricsTranslationKey
import com.ljyh.mei.constants.FlymeStatusBarLyricsEnabledKey
import com.ljyh.mei.constants.LyricBlurEnabledKey
import com.ljyh.mei.constants.LyricDuetAlignmentEnabledKey
import com.ljyh.mei.constants.LyricGlowEnabledKey
import com.ljyh.mei.constants.LyricLiftEnabledKey
import com.ljyh.mei.constants.LyricLineBalanceEnabledKey
import com.ljyh.mei.constants.LyricLongToneEnabledKey
import com.ljyh.mei.constants.LyricMotionStyleKey
import com.ljyh.mei.constants.LyricRomanizationEnabledKey
import com.ljyh.mei.constants.LyricSmartWordByWordEnabledKey
import com.ljyh.mei.constants.LyricTextSize
import com.ljyh.mei.constants.LyricTranslationEnabledKey
import com.ljyh.mei.constants.NormalLyricTextSizeKey
import com.ljyh.mei.constants.NormalLyricTextWeightKey
import com.ljyh.mei.constants.SystemLyricsEnabledKey
import com.ljyh.mei.constants.TranslationLyricTextWeightKey
import com.ljyh.mei.ui.local.LocalNavController
import com.ljyh.mei.ui.local.LocalPlayerAwareWindowInsets
import com.ljyh.mei.ui.navigation.MeiloXPinnedListPage
import com.ljyh.mei.utils.FlymeSystem
import com.ljyh.mei.utils.rememberEnumPreference
import com.ljyh.mei.utils.rememberPreference
import io.github.neoruaa.glasmio.ui.GlasmioAlertButtonRole
import io.github.neoruaa.glasmio.ui.GlasmioAlertButtonSpec
import io.github.neoruaa.glasmio.ui.GlasmioAlertDialog
import io.github.neoruaa.glasmio.ui.GlasmioListRow
import io.github.neoruaa.glasmio.ui.GlasmioPopUpButton
import io.github.neoruaa.glasmio.ui.GlasmioSlider
import kotlin.math.roundToInt

@Composable
fun LyricsSettings() {
    val navController = LocalNavController.current
    val insets = LocalPlayerAwareWindowInsets.current.asPaddingValues()

    val (primarySize, setPrimarySize) = rememberEnumPreference(NormalLyricTextSizeKey, LyricTextSize.Size34)
    val (primaryWeight, setPrimaryWeight) = rememberPreference(NormalLyricTextWeightKey, 800)
    val (secondarySize, setSecondarySize) = rememberEnumPreference(AccompanimentLyricTextSizeKey, LyricTextSize.Size18)
    val (secondaryWeight, setSecondaryWeight) = rememberPreference(TranslationLyricTextWeightKey, 700)

    val (lineBalance, onLineBalance) = rememberPreference(LyricLineBalanceEnabledKey, false)
    val (duetAlignment, onDuetAlignment) = rememberPreference(LyricDuetAlignmentEnabledKey, false)
    val (translation, onTranslation) = rememberPreference(LyricTranslationEnabledKey, true)
    val (romanization, onRomanization) = rememberPreference(LyricRomanizationEnabledKey, true)

    val (motionStyle, onMotionStyle) = rememberPreference(LyricMotionStyleKey, "snappy")
    val (smartWordByWord, onSmartWordByWord) = rememberPreference(LyricSmartWordByWordEnabledKey, true)
    val (lyricBlur, onLyricBlur) = rememberPreference(LyricBlurEnabledKey, true)
    val (glow, onGlow) = rememberPreference(LyricGlowEnabledKey, true)
    val (lift, onLift) = rememberPreference(LyricLiftEnabledKey, true)
    val (longTone, onLongTone) = rememberPreference(LyricLongToneEnabledKey, true)

    val (systemLyrics, onSystemLyrics) = rememberPreference(SystemLyricsEnabledKey, true)
    val (bluetoothLyrics, onBluetoothLyrics) = rememberPreference(BluetoothLyricsEnabledKey, false)
    val (flymeLyrics, onFlymeLyrics) = rememberPreference(FlymeStatusBarLyricsEnabledKey, false)
    val (floatingTranslation, onFloatingTranslation) = rememberPreference(FloatingLyricsTranslationKey, true)
    val (floatingNext, onFloatingNext) = rememberPreference(FloatingLyricsNextLineKey, true)
    val (storedFloatingScale, onFloatingScale) = rememberPreference(FloatingLyricsFontScaleKey, 1f)
    var floatingScalePreview by remember { mutableStateOf<Float?>(null) }
    val floatingScale = floatingScalePreview ?: storedFloatingScale

    MeiloXPinnedListPage(
        title = stringResource(R.string.lyrics_settings),
        onNavigateBack = navController::navigateUp,
        bottomPadding = insets.calculateBottomPadding(),
    ) {
        item {
            LyricStylePreviewCard(
                primarySizeSp = primarySize.text,
                primaryWeight = primaryWeight,
                secondarySizeSp = secondarySize.text,
                secondaryWeight = secondaryWeight,
                showTranslation = translation,
                lineBalance = lineBalance,
                blurEnabled = lyricBlur,
                glowEnabled = glow,
            )
        }
        item {
            SettingsGroup("字体与字号") {
                LyricWeightSlider("字体字重", primaryWeight, setPrimaryWeight)
                LyricSize("歌词字号", primarySize, 16..48, setPrimarySize)
                LyricWeightSlider("翻译字重", secondaryWeight, setSecondaryWeight)
                LyricSize("翻译字号", secondarySize, 16..36, setSecondarySize)
            }
        }
        item {
            SettingsGroup("排版与内容") {
                LyricsToggleRow(
                    title = "平衡行模式",
                    checked = lineBalance,
                    onCheckedChange = onLineBalance,
                    description = "将歌词的每行字数进行平衡，使版式更整齐。对于某些语言的歌词，可能存在副作用。",
                )
                LyricsToggleRow(
                    title = "对唱分栏对齐",
                    checked = duetAlignment,
                    onCheckedChange = onDuetAlignment,
                    description = "对唱歌曲自动按演唱者左右分栏显示；关闭后全部左对齐并以完整宽度排版。",
                )
                LyricsToggleRow(
                    title = stringResource(R.string.lyrics_translation),
                    checked = translation,
                    onCheckedChange = onTranslation,
                )
                LyricsToggleRow(
                    title = "显示音译/罗马音",
                    checked = romanization,
                    onCheckedChange = onRomanization,
                    description = "当 TTML 或 KRC 歌词包含音译/罗马音时，与翻译同时显示。",
                )
            }
        }
        item {
            SettingsGroup("动效") {
                GlasmioListRow(
                    title = "歌词动画",
                    trailing = {
                        GlasmioPopUpButton(
                            selected = motionStyle,
                            items = listOf("snappy", "gentle"),
                            onSelected = onMotionStyle,
                            label = { if (it == "gentle") "柔和" else "迅捷" },
                        )
                    },
                )
                LyricsToggleRow("智能逐字歌词", smartWordByWord, onSmartWordByWord)
                LyricsToggleRow("歌词模糊", lyricBlur, onLyricBlur)
                LyricsToggleRow(
                    title = "HDR 高光（实验性）",
                    checked = glow,
                    onCheckedChange = onGlow,
                    description = "需要 Android 14 以上和支持 HDR 的屏幕，否则自动退回叠加泛光；强度越高越耗电。",
                )
                LyricsToggleRow(stringResource(R.string.lyrics_lift), lift, onLift)
                LyricsToggleRow(stringResource(R.string.lyrics_long_tone), longTone, onLongTone)
            }
        }
        item {
            SettingsGroup(stringResource(R.string.external_devices_settings)) {
                LyricsToggleRow(stringResource(R.string.bluetooth_lyrics_enabled), bluetoothLyrics, onBluetoothLyrics)
            }
        }
        item {
            SettingsGroup(
                title = stringResource(R.string.system_lyrics_settings),
                footer = stringResource(R.string.system_lyrics_usage),
            ) {
                LyricsToggleRow(stringResource(R.string.system_lyrics_enabled), systemLyrics, onSystemLyrics)
                FlymeStatusBarLyricsSetting(flymeLyrics, onFlymeLyrics)
            }
        }
        item {
            SettingsGroup(
                title = stringResource(R.string.floating_lyrics_settings),
                footer = stringResource(R.string.floating_lyrics_usage),
            ) {
                LyricsToggleRow(stringResource(R.string.floating_lyrics_translation), floatingTranslation, onFloatingTranslation)
                LyricsToggleRow(stringResource(R.string.floating_lyrics_next_line), floatingNext, onFloatingNext)
                SettingsSliderRow(
                    title = stringResource(R.string.floating_lyrics_size),
                    valueLabel = "${(floatingScale * 100).toInt()}%",
                ) {
                    GlasmioSlider(
                        value = floatingScale,
                        onValueChange = { floatingScalePreview = it },
                        modifier = Modifier.fillMaxWidth(),
                        valueRange = .75f..1.35f,
                        onValueChangeFinished = {
                            onFloatingScale(floatingScalePreview ?: storedFloatingScale)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun LyricStylePreviewCard(
    primarySizeSp: Int,
    primaryWeight: Int,
    secondarySizeSp: Int,
    secondaryWeight: Int,
    showTranslation: Boolean,
    lineBalance: Boolean,
    blurEnabled: Boolean,
    glowEnabled: Boolean,
) {
    val shape = RoundedCornerShape(22.dp)
    val mainStyle = TextStyle(
        fontSize = primarySizeSp.sp,
        lineHeight = (primarySizeSp * 1.18f).sp,
        fontWeight = FontWeight(primaryWeight.coerceIn(100, 900)),
        lineBreak = if (lineBalance) LineBreak.Heading else LineBreak.Simple,
    )
    val subStyle = TextStyle(
        fontSize = secondarySizeSp.sp,
        lineHeight = (secondarySizeSp * 1.3f).sp,
        fontWeight = FontWeight(secondaryWeight.coerceIn(100, 900)),
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF1D1E26), Color(0xFF121318))))
            .border(0.75.dp, Color.White.copy(alpha = 0.08f), shape)
            .padding(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "I know, I know I've let you down",
                    style = mainStyle,
                    color = Color.White,
                    modifier = if (glowEnabled) Modifier.graphicsLayer {
                        blendMode = BlendMode.Plus
                        compositingStrategy = CompositingStrategy.Offscreen
                    } else Modifier,
                )
                if (showTranslation) {
                    Text(
                        text = "我知道，我让你失望了",
                        style = subStyle,
                        color = Color.White.copy(alpha = 0.72f),
                    )
                }
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = if (blurEnabled) Modifier.blur(1.2.dp) else Modifier,
            ) {
                Text(
                    text = "I've been a fool to myself",
                    style = mainStyle,
                    color = Color.White.copy(alpha = 0.55f),
                )
                if (showTranslation) {
                    Text(
                        text = "我一直在自欺欺人",
                        style = subStyle,
                        color = Color.White.copy(alpha = 0.28f),
                    )
                }
            }
            Text(
                text = "预览：当前歌词样式（${primarySizeSp}sp · 字重 $primaryWeight）",
                fontSize = 12.5.sp,
                color = Color.White.copy(alpha = 0.45f),
            )
        }
    }
}

@Composable
internal fun FlymeStatusBarLyricsSetting(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    isFlyme: Boolean = FlymeSystem.isFlyme,
) {
    val showWarning = rememberSaveable { mutableStateOf(false) }
    val onToggle: (Boolean) -> Unit = { requested ->
        if (requested && !isFlyme) showWarning.value = true
        else onCheckedChange(requested)
    }
    key(checked, showWarning.value) {
        LyricsToggleRow(
            stringResource(R.string.flyme_status_bar_lyrics),
            checked,
            onToggle,
            Modifier.semantics {
                toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
                onClick { onToggle(!checked); true }
            },
        )
    }
    GlasmioAlertDialog(
        visible = showWarning.value,
        onDismissRequest = { showWarning.value = false },
        title = stringResource(R.string.flyme_status_bar_lyrics),
        message = stringResource(R.string.flyme_status_bar_lyrics_warning),
        buttons = listOf(
            GlasmioAlertButtonSpec(
                label = stringResource(android.R.string.cancel),
                role = GlasmioAlertButtonRole.Cancel,
                onClick = { showWarning.value = false },
            ),
            GlasmioAlertButtonSpec(
                label = stringResource(android.R.string.ok),
                onClick = {
                    showWarning.value = false
                    onCheckedChange(true)
                },
            ),
        ),
    )
}

@Composable
private fun LyricsToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    toggleModifier: Modifier = Modifier,
    description: String? = null,
) = SettingsToggleRow(
    title = title,
    symbol = null,
    checked = checked,
    onCheckedChange = onCheckedChange,
    description = description,
    toggleModifier = toggleModifier,
)

@Composable
private fun LyricWeightSlider(title: String, weight: Int, setWeight: (Int) -> Unit) {
    var draftWeight by remember { mutableStateOf<Int?>(null) }
    val displayed = draftWeight ?: weight.coerceIn(100, 900)
    SettingsSliderRow(title = title, valueLabel = "$displayed") {
        GlasmioSlider(
            value = displayed.toFloat(),
            onValueChange = { draftWeight = ((it / 100f).roundToInt() * 100).coerceIn(100, 900) },
            onValueChangeFinished = {
                setWeight(draftWeight ?: weight)
                draftWeight = null
            },
            valueRange = 100f..900f,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun LyricSize(
    title: String,
    savedSize: LyricTextSize,
    range: IntRange,
    setSize: (LyricTextSize) -> Unit,
) {
    val size = savedSize.text.coerceIn(range)
    var draftSize by remember { mutableStateOf<Int?>(null) }
    val displayedSize = draftSize ?: size
    val valueLabel = "$displayedSize sp"
    SettingsSliderRow(title = title, valueLabel = valueLabel) {
        GlasmioSlider(
            value = displayedSize.toFloat(),
            onValueChange = { draftSize = it.roundToInt().coerceIn(range) },
            onValueChangeFinished = {
                val selectedSize = draftSize ?: size
                setSize(LyricTextSize.entries.first { it.text == selectedSize })
                draftSize = null
            },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            modifier = Modifier.fillMaxWidth().semantics {
                contentDescription = title
                stateDescription = valueLabel
            },
        )
    }
}
