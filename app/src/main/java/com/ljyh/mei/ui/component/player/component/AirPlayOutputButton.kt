package com.ljyh.mei.ui.component.player.component

import android.content.Context
import android.content.Intent
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import coil3.compose.rememberAsyncImagePainter
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private data class OutputRouteItem(
    val name: String,
    val isActive: Boolean,
    val isPhone: Boolean
)

private val AppleOutEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private const val AIRPLAY_ANIM_MS = 480
private const val AIRPLAY_EXIT_MS = 220

@Composable
fun AirPlayOutputButton(
    modifier: Modifier = Modifier,
    iconTint: Color = Color.White,
    title: String = "",
    artist: String = "",
    coverUrl: String = "",
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val audioManager = remember {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }
    var expanded by remember { mutableStateOf(false) }
    var anchorTopRootY by remember { mutableFloatStateOf(0f) }
    val maxVolume = remember {
        audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    }
    var currentVolume by remember {
        mutableIntStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC))
    }
    var routes by remember { mutableStateOf(queryOutputRoutes(audioManager)) }
    val volFraction = (currentVolume.toFloat() / maxVolume.toFloat()).coerceIn(0f, 1f)
    val updateVolume: (Float) -> Unit = { frac ->
        val target = (frac.coerceIn(0f, 1f) * maxVolume).roundToInt()
        if (target != currentVolume) {
            currentVolume = target
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
    }
    val popupWidth = (LocalConfiguration.current.screenWidthDp * 0.78f).dp
    val iconScope = rememberCoroutineScope()
    val iconScale = remember { Animatable(1f) }
    val waveProgress = remember { Animatable(0f) }
    val badgeAlpha by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = tween(durationMillis = if (expanded) 240 else 180),
        label = "airplayBadge"
    )

    Box(
        modifier = modifier
            .size(40.dp)
            .onGloballyPositioned { coords ->
                anchorTopRootY = coords.positionInRoot().y
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                routes = queryOutputRoutes(audioManager)
                onClick?.invoke()
                expanded = true
                iconScope.launch {
                    iconScale.snapTo(0.82f)
                    iconScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(dampingRatio = 0.52f, stiffness = 420f)
                    )
                }
                iconScope.launch {
                    waveProgress.snapTo(0f)
                    waveProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = AIRPLAY_ANIM_MS, easing = AppleOutEasing)
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (badgeAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .graphicsLayer { alpha = badgeAlpha }
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.30f))
                    .border(0.7.dp, Color.White.copy(alpha = 0.44f), CircleShape)
            )
        }

        AirPlayIcon(
            tint = iconTint,
            waveProgress = waveProgress.value,
            isActive = expanded,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer {
                    scaleX = iconScale.value
                    scaleY = iconScale.value
                }
        )

        if (expanded) {
            val scope = rememberCoroutineScope()
            val progress = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = AIRPLAY_ANIM_MS, easing = AppleOutEasing)
                )
            }
            val dismiss: (Boolean) -> Unit = { openSwitcher ->
                scope.launch {
                    progress.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = AIRPLAY_EXIT_MS, easing = AppleOutEasing)
                    )
                    expanded = false
                    if (openSwitcher) openMediaOutputSwitcher(context)
                }
            }

            val viewHeightPx = view.height.takeIf { it > 0 }?.toFloat() ?: 0f
            val bottomGapDp = if (viewHeightPx > 0f && anchorTopRootY > 0f) {
                with(density) { (viewHeightPx - anchorTopRootY).toDp() + 12.dp }.coerceIn(72.dp, 200.dp)
            } else {
                96.dp
            }

            Popup(
                alignment = Alignment.BottomCenter,
                properties = PopupProperties(focusable = true),
                onDismissRequest = { dismiss(false) }
            ) {
                val p = progress.value.coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.24f * p))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { dismiss(false) }
                        ),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = bottomGapDp)
                            .width(popupWidth)
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(0.5f, 1f)
                                val s = 0.28f + 0.72f * p
                                scaleX = s
                                scaleY = s
                                translationY = (1f - p) * 20.dp.toPx()
                                alpha = (p * 1.35f).coerceIn(0f, 1f)
                            }
                            .clip(RoundedCornerShape(34.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xCC3C3939),
                                        Color(0xD42A2828)
                                    )
                                )
                            )
                            .border(
                                width = 0.6.dp,
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(34.dp)
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {}
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(11.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.12f))
                                ) {
                                    if (coverUrl.isNotBlank()) {
                                        Image(
                                            painter = rememberAsyncImagePainter(coverUrl),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title.ifBlank { "当前播放" },
                                        color = Color.White,
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (artist.isNotBlank()) {
                                        Text(
                                            text = artist,
                                            color = Color.White.copy(alpha = 0.62f),
                                            fontSize = 13.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            MasterVolumeRow(
                                volumeFraction = volFraction,
                                onVolumeChange = updateVolume
                            )

                            routes.filterNot { it.isActive }.forEach { route ->
                                InactiveRoutePill(
                                    title = route.name,
                                    isPhone = route.isPhone,
                                    onClick = { dismiss(true) }
                                )
                            }

                            routes.filter { it.isActive }.forEach { route ->
                                ActiveRouteVolumePill(
                                    title = route.name,
                                    isPhone = route.isPhone,
                                    volumeFraction = volFraction,
                                    onVolumeChange = updateVolume
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(Color.White.copy(alpha = 0.11f))
                                    .clickable { dismiss(true) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "更多内容",
                                    color = Color.White.copy(alpha = 0.94f),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MasterVolumeRow(
    volumeFraction: Float,
    onVolumeChange: (Float) -> Unit
) {
    var widthPx by remember { mutableFloatStateOf(1f) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SpeakerGlyph(high = false, tint = Color.White.copy(alpha = 0.52f))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(24.dp)
                .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(Unit) {
                    detectTapGestures { offset -> onVolumeChange(offset.x / widthPx) }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        onVolumeChange(change.position.x / widthPx)
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.5.dp)
                    .clip(RoundedCornerShape(2.5.dp))
                    .background(Color.White.copy(alpha = 0.22f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(volumeFraction.coerceIn(0f, 1f))
                        .background(Color.White.copy(alpha = 0.92f))
                )
            }
        }
        SpeakerGlyph(high = true, tint = Color.White.copy(alpha = 0.52f))
    }
}

@Composable
private fun ActiveRouteVolumePill(
    title: String,
    isPhone: Boolean,
    volumeFraction: Float,
    onVolumeChange: (Float) -> Unit
) {
    var widthPx by remember { mutableFloatStateOf(1f) }
    val dark = Color(0xFF1C1C1E)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(25.dp))
            .background(Color.White.copy(alpha = 0.24f))
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(Unit) {
                detectTapGestures { offset -> onVolumeChange(offset.x / widthPx) }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    onVolumeChange(change.position.x / widthPx)
                }
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(volumeFraction.coerceIn(0f, 1f))
                .background(Color.White.copy(alpha = 0.90f))
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DeviceGlyph(isPhone = isPhone, tint = dark)
            Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                color = dark,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(dark),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(11.dp)) {
                    val p = Path().apply {
                        moveTo(size.width * 0.12f, size.height * 0.54f)
                        lineTo(size.width * 0.40f, size.height * 0.80f)
                        lineTo(size.width * 0.88f, size.height * 0.22f)
                    }
                    drawPath(
                        path = p,
                        color = Color.White,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }
    }
}

@Composable
private fun InactiveRoutePill(
    title: String,
    isPhone: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(25.dp))
            .background(Color.White.copy(alpha = 0.11f))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DeviceGlyph(isPhone = isPhone, tint = Color.White.copy(alpha = 0.92f))
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            color = Color.White.copy(alpha = 0.94f),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DeviceGlyph(isPhone: Boolean, tint: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        if (isPhone) {
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.26f, h * 0.10f),
                size = Size(w * 0.48f, h * 0.80f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawLine(
                color = tint,
                start = Offset(w * 0.42f, h * 0.20f),
                end = Offset(w * 0.58f, h * 0.20f),
                strokeWidth = 1.3.dp.toPx(),
                cap = StrokeCap.Round
            )
        } else {
            drawCircle(
                color = tint,
                radius = w * 0.36f,
                center = Offset(w * 0.5f, h * 0.52f)
            )
            drawOval(
                color = tint.copy(alpha = 0.35f),
                topLeft = Offset(w * 0.30f, h * 0.18f),
                size = Size(w * 0.40f, h * 0.14f)
            )
        }
    }
}

@Composable
private fun SpeakerGlyph(high: Boolean, tint: Color) {
    Canvas(modifier = Modifier.size(15.dp)) {
        val w = size.width
        val h = size.height
        val cone = Path().apply {
            moveTo(w * 0.12f, h * 0.36f)
            lineTo(w * 0.36f, h * 0.36f)
            lineTo(w * 0.58f, h * 0.18f)
            lineTo(w * 0.58f, h * 0.82f)
            lineTo(w * 0.36f, h * 0.64f)
            lineTo(w * 0.12f, h * 0.64f)
            close()
        }
        drawPath(path = cone, color = tint)
        if (high) {
            listOf(0.22f, 0.38f).forEach { r ->
                drawArc(
                    color = tint,
                    startAngle = -45f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(w * (0.56f - r * 0.4f), h * (0.5f - r)),
                    size = Size(w * r * 1.4f, h * r * 2f),
                    style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Composable
private fun AirPlayIcon(
    tint: Color,
    waveProgress: Float = 0f,
    isActive: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.085f
        val cx = w * 0.5f
        val cy = h * 0.48f
        val baseAlpha = if (isActive) 1f else 0.90f

        val rings = listOf(0.14f, 0.28f, 0.42f)
        rings.forEachIndexed { idx, factor ->
            val r = w * factor
            val centerWave = (idx + 1) / 3.4f
            val pulse = if (waveProgress > 0f && waveProgress < 1f) {
                (1f - abs(waveProgress - centerWave) * 3.5f).coerceIn(0f, 1f)
            } else 0f
            val alpha = (baseAlpha * (0.72f + 0.28f * pulse)).coerceIn(0f, 1f)
            drawArc(
                color = tint.copy(alpha = if (waveProgress > 0f && waveProgress < 1f) alpha else tint.alpha * baseAlpha),
                startAngle = 138f,
                sweepAngle = 264f,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = stroke * (1f + 0.32f * pulse), cap = StrokeCap.Round)
            )
        }

        val tri = Path().apply {
            moveTo(cx, h * 0.62f)
            lineTo(cx - w * 0.23f, h * 0.90f)
            lineTo(cx + w * 0.23f, h * 0.90f)
            close()
        }
        drawPath(path = tri, color = tint.copy(alpha = tint.alpha * baseAlpha))
    }
}

private fun queryOutputRoutes(audioManager: AudioManager): List<OutputRouteItem> {
    val devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
    val bluetooth = devices.firstOrNull {
        it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                (it.type == AudioDeviceInfo.TYPE_BLE_HEADSET || it.type == AudioDeviceInfo.TYPE_BLE_SPEAKER))
    }
    val wired = devices.firstOrNull {
        it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
            it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
            it.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
            it.type == AudioDeviceInfo.TYPE_USB_DEVICE
    }
    val btName = bluetooth?.productName?.toString()?.takeIf { it.isNotBlank() }
    val wiredName = wired?.productName?.toString()?.takeIf { it.isNotBlank() } ?: "有线 / USB 耳机"

    return when {
        bluetooth != null -> listOf(
            OutputRouteItem("本机扬声器", isActive = false, isPhone = true),
            OutputRouteItem(btName ?: "蓝牙音频", isActive = true, isPhone = false)
        )
        wired != null -> listOf(
            OutputRouteItem("本机扬声器", isActive = false, isPhone = true),
            OutputRouteItem(wiredName, isActive = true, isPhone = false)
        )
        else -> listOf(
            OutputRouteItem("蓝牙设备", isActive = false, isPhone = false),
            OutputRouteItem("本机扬声器", isActive = true, isPhone = true)
        )
    }
}

private fun openMediaOutputSwitcher(context: Context) {
    val candidates = listOf(
        Intent("com.android.systemui.action.LAUNCH_MEDIA_OUTPUT_DIALOG")
            .putExtra("package_name", context.packageName),
        Intent(Settings.ACTION_BLUETOOTH_SETTINGS),
        Intent(Settings.ACTION_SOUND_SETTINGS)
    )
    for (intent in candidates) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
            return
        }
    }
}
