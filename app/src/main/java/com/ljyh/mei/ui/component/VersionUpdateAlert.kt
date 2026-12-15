package com.ljyh.mei.ui.component

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.format.Formatter
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.ljyh.mei.BuildConfig
import com.ljyh.mei.R
import com.ljyh.mei.ui.component.utils.rememberAlertContent
import com.ljyh.mei.utils.VersionUpdateResult
import io.github.neoruaa.glasmio.ui.GlasmioAlertButtonRole
import io.github.neoruaa.glasmio.ui.GlasmioAlertButtonSpec
import io.github.neoruaa.glasmio.ui.GlasmioAlertDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

@Composable
internal fun UpdateAlertDialog(
    visible: Boolean,
    title: String,
    message: String? = null,
    buttons: List<GlasmioAlertButtonSpec>,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    GlasmioAlertDialog(
        visible = visible,
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        title = title,
        message = message,
        buttons = buttons,
        content = content,
    )
}

@Composable
fun VersionUpdateAlert(
    result: VersionUpdateResult?,
    onDismiss: () -> Unit,
) {
    val visible = result != null
    val displayedResult = rememberAlertContent(result) ?: return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isDownloading by remember(displayedResult) { mutableStateOf(false) }
    var progress by remember(displayedResult) { mutableStateOf<Float?>(null) }
    var downloadedApk by remember(displayedResult) { mutableStateOf<File?>(null) }
    var downloadError by remember(displayedResult) { mutableStateOf<String?>(null) }
    var downloadJob by remember(displayedResult) { mutableStateOf<Job?>(null) }
    var meteredConfirmation by remember(displayedResult) { mutableStateOf(false) }

    when (val current = displayedResult) {
        is VersionUpdateResult.UpdateAvailable -> {
            val isDirectApk = !current.requiresLogin &&
                current.releaseUrl.substringBefore('?').endsWith(".apk", ignoreCase = true)
            val sizeText = current.apkSizeBytes.takeIf { it > 0L }?.let {
                Formatter.formatFileSize(context, it)
            }.orEmpty()

            fun startDownload() {
                downloadError = null
                isDownloading = true
                progress = null
                downloadJob = scope.launch {
                    val resultFile = downloadApk(context, current.releaseUrl) { p ->
                        progress = p
                    }
                    isDownloading = false
                    if (resultFile != null) {
                        downloadedApk = resultFile
                        installApk(context, resultFile)
                    } else {
                        downloadError = "下载失败，请检查网络或稍后重试"
                    }
                }
            }

            if (meteredConfirmation) {
                UpdateAlertDialog(
                    visible = visible,
                    title = "使用移动网络下载？",
                    message = if (sizeText.isNotBlank()) {
                        "当前处于移动数据网络，安装包约 $sizeText，确定继续下载吗？"
                    } else {
                        "当前处于移动数据网络，确定继续下载更新吗？"
                    },
                    buttons = listOf(
                        GlasmioAlertButtonSpec(
                            label = stringResource(R.string.cancel),
                            role = GlasmioAlertButtonRole.Cancel,
                            onClick = { meteredConfirmation = false },
                        ),
                        GlasmioAlertButtonSpec(
                            label = "继续下载",
                            onClick = {
                                meteredConfirmation = false
                                startDownload()
                            },
                        ),
                    ),
                )
                return
            }

            val buttons = buildList {
                add(
                    GlasmioAlertButtonSpec(
                        label = if (isDownloading) stringResource(R.string.cancel) else "稍后再说",
                        role = GlasmioAlertButtonRole.Cancel,
                        onClick = {
                            downloadJob?.cancel()
                            isDownloading = false
                            onDismiss()
                        },
                    ),
                )
                if (!isDownloading) {
                    add(
                        GlasmioAlertButtonSpec(
                            label = when {
                                downloadedApk != null -> "立即安装"
                                isDirectApk -> "下载并安装"
                                else -> stringResource(R.string.about_open_update)
                            },
                            onClick = {
                                val readyApk = downloadedApk
                                if (readyApk != null && readyApk.exists()) {
                                    installApk(context, readyApk)
                                    return@GlasmioAlertButtonSpec
                                }
                                if (!isDirectApk) {
                                    onDismiss()
                                    runCatching {
                                        if (current.requiresLogin) {
                                            Toast.makeText(
                                                context,
                                                R.string.about_beta_download_login_required,
                                                Toast.LENGTH_LONG,
                                            ).show()
                                        }
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(current.releaseUrl))
                                        context.startActivity(Intent.createChooser(intent, null))
                                    }
                                    return@GlasmioAlertButtonSpec
                                }
                                val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                                if (cm?.isActiveNetworkMetered == true) {
                                    meteredConfirmation = true
                                } else {
                                    startDownload()
                                }
                            },
                        ),
                    )
                }
            }

            val dialogTitle = when {
                isDownloading -> "正在下载更新"
                downloadedApk != null -> "更新已就绪"
                current.comparisonKnown -> stringResource(R.string.about_update_available_title)
                else -> stringResource(R.string.about_beta_latest_build_title)
            }

            UpdateAlertDialog(
                visible = visible,
                title = dialogTitle,
                buttons = buttons,
            ) {
                val foreground = LocalContentColor.current
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = current.latestTag,
                        fontSize = 22.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    val metadata = listOfNotNull(
                        current.publishedAt?.takeIf { it.isNotBlank() },
                        sizeText.takeIf { it.isNotBlank() },
                    ).joinToString("  ·  ")
                    if (metadata.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = metadata,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = foreground.copy(alpha = 0.55f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = foreground.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "更新内容",
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = foreground.copy(alpha = 0.6f),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (current.releaseNotes.isEmpty()) {
                        Text(
                            text = if (current.comparisonKnown) {
                                "当前版本：${current.currentBuildLabel ?: BuildConfig.VERSION_NAME}"
                            } else {
                                stringResource(
                                    R.string.about_beta_comparison_unavailable_message,
                                    current.latestTag,
                                    current.currentBuildLabel ?: BuildConfig.VERSION_NAME,
                                )
                            },
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = foreground.copy(alpha = 0.65f),
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            current.releaseNotes.forEach { note ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Text(
                                        text = "\u2022",
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
                                        color = foreground.copy(alpha = 0.4f),
                                    )
                                    Text(
                                        text = note,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
                                        color = foreground.copy(alpha = 0.85f),
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }

                    if (isDownloading) {
                        Spacer(modifier = Modifier.height(16.dp))
                        val p = progress
                        if (p != null) {
                            LinearProgressIndicator(
                                progress = { p },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "已下载 ${(p * 100).toInt()}%",
                                fontSize = 12.sp,
                                color = foreground.copy(alpha = 0.6f),
                                modifier = Modifier.align(Alignment.End),
                            )
                        } else {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "正在连接…",
                                fontSize = 12.sp,
                                color = foreground.copy(alpha = 0.6f),
                                modifier = Modifier.align(Alignment.End),
                            )
                        }
                    } else if (downloadError != null) {
                        Text(
                            text = downloadError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 10.dp),
                        )
                    }
                }
            }
        }

        VersionUpdateResult.UpToDate -> {
            UpdateAlertDialog(
                visible = visible,
                title = stringResource(R.string.about_update_up_to_date_title),
                message = stringResource(
                    R.string.about_update_up_to_date_message,
                    BuildConfig.VERSION_NAME,
                ),
                buttons = listOf(
                    GlasmioAlertButtonSpec(
                        label = stringResource(R.string.done),
                        role = GlasmioAlertButtonRole.Cancel,
                        onClick = onDismiss,
                    ),
                ),
            )
        }

        VersionUpdateResult.Failed -> {
            UpdateAlertDialog(
                visible = visible,
                title = stringResource(R.string.about_update_failed_title),
                message = stringResource(R.string.about_update_failed_message),
                buttons = listOf(
                    GlasmioAlertButtonSpec(
                        label = stringResource(R.string.done),
                        role = GlasmioAlertButtonRole.Cancel,
                        onClick = onDismiss,
                    ),
                ),
            )
        }
    }
}

private suspend fun downloadApk(
    context: Context,
    urlStr: String,
    onProgress: (Float?) -> Unit,
): File? = withContext(Dispatchers.IO) {
    runCatching {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val partFile = File(dir, "Luno-update.apk.part")
        val targetFile = File(dir, "Luno-update.apk")

        var currentUrl = urlStr
        var conn: HttpURLConnection? = null
        for (i in 0 until 5) {
            val c = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15_000
                readTimeout = 60_000
                setRequestProperty("Accept", "application/octet-stream")
            }
            val code = c.responseCode
            if (code in 300..399) {
                val loc = c.getHeaderField("Location")
                c.disconnect()
                if (loc.isNullOrBlank()) return@runCatching null
                currentUrl = loc
            } else {
                conn = c
                break
            }
        }
        val activeConn = conn ?: return@runCatching null
        try {
            if (activeConn.responseCode !in 200..299) return@runCatching null
            val total = activeConn.contentLengthLong
            var downloaded = 0L
            activeConn.inputStream.use { input ->
                partFile.outputStream().use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (total > 0) {
                            withContext(Dispatchers.Main) {
                                onProgress((downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                    }
                }
            }
            if (targetFile.exists()) targetFile.delete()
            if (!partFile.renameTo(targetFile)) return@runCatching null
            targetFile
        } finally {
            activeConn.disconnect()
        }
    }.getOrNull()
}

private fun installApk(context: Context, apkFile: File) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
        Toast.makeText(context, "请先允许安装未知来源应用，授权后再次点击“立即安装”", Toast.LENGTH_LONG).show()
        val permIntent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(permIntent)
        return
    }
    val uri = FileProvider.getUriForFile(context, "${BuildConfig.APPLICATION_ID}.fileprovider", apkFile)
    val installIntent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/vnd.android.package-archive")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(installIntent)
}
