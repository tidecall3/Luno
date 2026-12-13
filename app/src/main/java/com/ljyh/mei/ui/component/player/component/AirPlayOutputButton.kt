package com.ljyh.mei.ui.component.player.component

import android.content.Context
import android.content.Intent
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.ui.GlasmioMenu
import io.github.neoruaa.glasmio.ui.GlasmioMenuItem

private data class OutputDeviceItem(
    val id: Int,
    val label: String,
    val isExternal: Boolean,
)

@Composable
fun AirPlayOutputButton(
    modifier: Modifier = Modifier,
    tint: Color = Color.White.copy(alpha = 0.72f),
    activeTint: Color = Color.White,
    viewportBounds: Rect? = null,
) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    var devices by remember { mutableStateOf(loadOutputDevices(context)) }
    val hasExternal = devices.any { it.isExternal }

    GlasmioMenu(
        expanded = expanded,
        onExpandedChange = {
            if (it) devices = loadOutputDevices(context)
            expanded = it
        },
        onClosed = { },
        itemCount = devices.size + 1,
        fullScreen = true,
        centerHorizontally = true,
        expandFromAnchor = Alignment.CenterHorizontally,
        viewportBounds = viewportBounds,
        anchorEnabled = true,
        anchor = { onClick ->
            Box(
                modifier = modifier
                    .size(42.dp)
                    .clickable(
                        interactionSource = null,
                        indication = null,
                        role = Role.Button,
                        onClick = onClick,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                AirPlayAudioIcon(
                    tint = if (expanded || hasExternal) activeTint else tint,
                )
            }
        },
    ) { childBackdrop, close ->
        devices.forEach { device ->
            GlasmioMenuItem(
                title = device.label,
                onClick = {
                    openAudioOutputSettings(context)
                    close()
                },
                checked = if (hasExternal) device.isExternal else !device.isExternal,
                backdrop = childBackdrop,
            )
        }
        GlasmioMenuItem(
            title = "切换输出设备…",
            onClick = {
                openAudioOutputSettings(context)
                close()
            },
            checked = false,
            backdrop = childBackdrop,
        )
    }
}

@Composable
private fun AirPlayAudioIcon(tint: Color) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.48f
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round)

        // 三层同心圆弧（开口朝下）
        listOf(0.40f, 0.27f, 0.14f).forEach { rFrac ->
            val r = w * rFrac
            drawArc(
                color = tint,
                startAngle = 128f,
                sweepAngle = 284f,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = stroke,
            )
        }

        // 底部实心三角
        val tri = Path().apply {
            moveTo(cx, h * 0.58f)
            lineTo(cx - w * 0.20f, h * 0.88f)
            lineTo(cx + w * 0.20f, h * 0.88f)
            close()
        }
        drawPath(tri, color = tint)
    }
}

private fun loadOutputDevices(context: Context): List<OutputDeviceItem> {
    val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return emptyList()
    val result = mutableListOf<OutputDeviceItem>()
    val seenLabels = mutableSetOf<String>()

    for (info in am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)) {
        val (label, external) = when (info.type) {
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
            AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> {
                val name = info.productName?.toString()?.takeIf { it.isNotBlank() } ?: "蓝牙音频设备"
                name to true
            }
            AudioDeviceInfo.TYPE_USB_DEVICE,
            AudioDeviceInfo.TYPE_USB_HEADSET -> {
                val name = info.productName?.toString()?.takeIf { it.isNotBlank() } ?: "USB 音频设备"
                name to true
            }
            AudioDeviceInfo.TYPE_WIRED_HEADSET,
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "有线耳机" to true
            AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "本机扬声器" to false
            else -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    (info.type == AudioDeviceInfo.TYPE_BLE_HEADSET || info.type == AudioDeviceInfo.TYPE_BLE_SPEAKER)
                ) {
                    val name = info.productName?.toString()?.takeIf { it.isNotBlank() } ?: "蓝牙 LE 设备"
                    name to true
                } else {
                    continue
                }
            }
        }
        if (seenLabels.add(label)) {
            result.add(OutputDeviceItem(info.id, label, external))
        }
    }
    if (result.isEmpty()) {
        result.add(OutputDeviceItem(0, "本机扬声器", false))
    }
    return result.sortedByDescending { it.isExternal }
}

private fun openAudioOutputSettings(context: Context) {
    val candidates = listOf(
        Intent("android.settings.panel.action.MEDIA_OUTPUT"),
        Intent("com.android.settings.panel.action.MEDIA_OUTPUT"),
        Intent(Settings.ACTION_BLUETOOTH_SETTINGS),
    )
    for (intent in candidates) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (intent.resolveActivity(context.packageManager) != null) {
            runCatching {
                context.startActivity(intent)
                return
            }
        }
    }
}
