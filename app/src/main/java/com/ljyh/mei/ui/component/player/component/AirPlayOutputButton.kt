package com.ljyh.mei.ui.component.player.component

import android.content.Context
import android.content.Intent
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.roundToInt

private data class OutputRouteItem(
    val name: String,
    val subtitle: String,
    val isActive: Boolean
)

@Composable
fun AirPlayOutputButton(
    modifier: Modifier = Modifier,
    iconTint: Color = Color.White,
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var showSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable {
                onClick?.invoke()
                showSheet = true
            },
        contentAlignment = Alignment.Center
    ) {
        AirPlayIcon(tint = iconTint, modifier = Modifier.size(22.dp))
    }

    if (showSheet) {
        AirPlayLiquidGlassSheet(
            context = context,
            onDismiss = { showSheet = false }
        )
    }
}

@Composable
private fun AirPlayIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.085f
        val cx = w * 0.5f
        val cy = h * 0.48f

        listOf(0.42f, 0.28f, 0.14f).forEach { factor ->
            val r = w * factor
            drawArc(
                color = tint,
                startAngle = 138f,
                sweepAngle = 264f,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }

        val tri = Path().apply {
            moveTo(cx, h * 0.62f)
            lineTo(cx - w * 0.23f, h * 0.90f)
            lineTo(cx + w * 0.23f, h * 0.90f)
            close()
        }
        drawPath(path = tri, color = tint)
    }
}

@Composable
private fun AirPlayLiquidGlassSheet(
    context: Context,
    onDismiss: () -> Unit
) {
    val audioManager = remember {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }
    val maxVolume = remember {
        audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    }
    var currentVolume by remember {
        mutableIntStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC))
    }
    val routes = remember { queryOutputRoutes(audioManager) }
    val activeRoute = routes.firstOrNull { it.isActive } ?: routes.first()
    val otherRoutes = routes.filterNot { it === activeRoute }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.42f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 28.dp)
                    .clip(RoundedCornerShape(34.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xCC2C2C30),
                                Color(0xD91A1A1D)
                            )
                        )
                    )
                    .border(
                        width = 0.8.dp,
                        color = Color.White.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(34.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "扬声器与电视",
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "完成",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { onDismiss() }
                    )
                }

                ActiveDeviceVolumePill(
                    title = activeRoute.name,
                    volumeFraction = currentVolume.toFloat() / maxVolume.toFloat(),
                    onVolumeFractionChange = { frac ->
                        val target = (frac.coerceIn(0f, 1f) * maxVolume).roundToInt()
                        if (target != currentVolume) {
                            currentVolume = target
                            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
                        }
                    }
                )

                otherRoutes.forEach { route ->
                    InactiveDevicePill(
                        title = route.name,
                        subtitle = route.subtitle,
                        onClick = { openMediaOutputSwitcher(context) }
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .border(
                            width = 0.7.dp,
                            color = Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .clickable { openMediaOutputSwitcher(context) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "切换系统音频输出",
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveDeviceVolumePill(
    title: String,
    volumeFraction: Float,
    onVolumeFractionChange: (Float) -> Unit
) {
    var widthPx by remember { mutableFloatStateOf(1f) }
    val pct = (volumeFraction.coerceIn(0f, 1f) * 100f).roundToInt()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .clip(RoundedCornerShape(31.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .border(
                width = 0.9.dp,
                color = Color.White.copy(alpha = 0.28f),
                shape = RoundedCornerShape(31.dp)
            )
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onVolumeFractionChange(offset.x / widthPx)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    onVolumeFractionChange(change.position.x / widthPx)
                }
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(volumeFraction.coerceIn(0f, 1f))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.34f),
                            Color.White.copy(alpha = 0.24f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "音量 $pct%",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(12.dp)) {
                    val p = Path().apply {
                        moveTo(size.width * 0.12f, size.height * 0.54f)
                        lineTo(size.width * 0.40f, size.height * 0.80f)
                        lineTo(size.width * 0.88f, size.height * 0.22f)
                    }
                    drawPath(
                        path = p,
                        color = Color(0xFF1A1A1D),
                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }
    }
}

@Composable
private fun InactiveDevicePill(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(29.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(
                width = 0.7.dp,
                color = Color.White.copy(alpha = 0.16f),
                shape = RoundedCornerShape(29.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White.copy(alpha = 0.90f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.56f),
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .border(1.5.dp, Color.White.copy(alpha = 0.45f), CircleShape)
        )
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

    val list = mutableListOf<OutputRouteItem>()
    when {
        bluetooth != null -> {
            list.add(OutputRouteItem(btName ?: "蓝牙音频", "已连接", true))
            list.add(OutputRouteItem("本机扬声器", "轻触切换", false))
        }
        wired != null -> {
            list.add(OutputRouteItem(wiredName, "已连接", true))
            list.add(OutputRouteItem("本机扬声器", "轻触切换", false))
        }
        else -> {
            list.add(OutputRouteItem("本机扬声器", "当前输出", true))
            list.add(OutputRouteItem("蓝牙设备", "前往配对或切换", false))
        }
    }
    return list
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
