package com.example.ui.components

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color as AndroidColor
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.local.ArtifactEntity
import com.example.ui.theme.CodeMonoFamily
import com.example.util.ArtifactExportHelper

@Composable
fun ArtifactStudioOverlay(
    artifact: ArtifactEntity,
    isStreaming: Boolean,
    onClose: () -> Unit,
    onRemix: (String) -> Unit,
    onAutoFix: (String) -> Unit
) {
    BackHandler {
        onClose()
    }

    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Preview, 1 = Code
    var reloadNonce by remember(artifact.id, artifact.htmlCode) { mutableIntStateOf(0) }
    var isFullscreen by remember { mutableStateOf(false) }
    var isPhoneFrame by remember(artifact.type) { mutableStateOf(artifact.type == "android") }
    var remixInput by remember { mutableStateOf("") }
    var runtimeError by remember(artifact.htmlCode) { mutableStateOf<String?>(null) }

    val quickRemixes = remember(artifact.type) {
        when (artifact.type) {
            "game" -> listOf(
                "Tambah efek partikel & screen shake",
                "Buat level makin menantang",
                "Ubah tema jadi neon cyberpunk",
                "Perbesar kontrol sentuh"
            )
            "android" -> listOf(
                "Tambah halaman pengaturan & tema gelap",
                "Tambah animasi transisi antar layar",
                "Lengkapi kode Kotlin Compose-nya",
                "Tambah fitur simpan data lokal"
            )
            "diagram" -> listOf(
                "Tambah detail penjelasan tiap node",
                "Buat warna diagram lebih kontras",
                "Ubah jadi slide presentasi interaktif",
                "Tambah tombol zoom & reset"
            )
            "ui" -> listOf(
                "Percantik tampilan ala Material 3",
                "Tambah tombol ekspor / simpan",
                "Tambah suara klik & animasi halus",
                "Tambahkan mode gelap"
            )
            else -> listOf(
                "Tambah reaksi sentuhan jari",
                "Buat warna lebih hidup & glowing",
                "Tambahkan slider kecepatan",
                "Ubah jadi lebih dramatis"
            )
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            if (!isFullscreen) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier.testTag("close_studio_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.close_studio)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = artifact.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = when (artifact.type) {
                                        "game" -> "Studio Game Interaktif"
                                        "android" -> "Prototipe App & APK"
                                        "diagram" -> "Diagram & Presentasi"
                                        "ui" -> "Mini App Interaktif"
                                        else -> "Studio Animasi 60fps"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            IconButton(
                                onClick = {
                                    isPhoneFrame = !isPhoneFrame
                                    selectedTab = 0
                                },
                                modifier = Modifier.testTag("frame_toggle_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhoneAndroid,
                                    contentDescription = stringResource(R.string.frame_toggle),
                                    tint = if (isPhoneFrame) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }

                            IconButton(
                                onClick = {
                                    val ok = ArtifactExportHelper.shareArtifactFile(
                                        context = context,
                                        title = artifact.title,
                                        content = artifact.htmlCode,
                                        extension = "html",
                                        mimeType = "text/html"
                                    )
                                    if (!ok) {
                                        Toast.makeText(
                                            context,
                                            "Gagal mengekspor file HTML.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                modifier = Modifier.testTag("share_artifact_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = stringResource(R.string.share_html)
                                )
                            }

                            IconButton(
                                onClick = {
                                    runtimeError = null
                                    reloadNonce++
                                },
                                modifier = Modifier.testTag("reload_artifact_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.reload_artifact)
                                )
                            }

                            IconButton(
                                onClick = {
                                    selectedTab = 0
                                    isFullscreen = true
                                },
                                modifier = Modifier.testTag("fullscreen_artifact_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Fullscreen,
                                    contentDescription = stringResource(R.string.fullscreen_toggle)
                                )
                            }
                        }

                        TabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            contentColor = MaterialTheme.colorScheme.primary
                        ) {
                            Tab(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(stringResource(R.string.tab_preview))
                                    }
                                },
                                modifier = Modifier.testTag("tab_preview")
                            )
                            Tab(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Code,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(stringResource(R.string.tab_code))
                                    }
                                },
                                modifier = Modifier.testTag("tab_code")
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
                contentAlignment = Alignment.Center
            ) {
                if (selectedTab == 0) {
                    if (isPhoneFrame && !isFullscreen) {
                        Surface(
                            shape = RoundedCornerShape(30.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(3.dp, MaterialTheme.colorScheme.outline),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .padding(horizontal = 24.dp, vertical = 14.dp)
                                .fillMaxSize()
                        ) {
                            ArtifactWebView(
                                htmlCode = artifact.htmlCode,
                                reloadNonce = reloadNonce,
                                onConsoleError = { err -> runtimeError = err },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(27.dp))
                            )
                        }
                    } else {
                        ArtifactWebView(
                            htmlCode = artifact.htmlCode,
                            reloadNonce = reloadNonce,
                            onConsoleError = { err -> runtimeError = err },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    if (runtimeError != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.96f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(12.dp)
                                .fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Error JS: ${runtimeError.orEmpty()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        val err = runtimeError.orEmpty()
                                        runtimeError = null
                                        if (!isStreaming) onAutoFix(err)
                                    },
                                    enabled = !isStreaming,
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.testTag("auto_fix_error_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoFixHigh,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.auto_fix_ai),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }

                    if (isFullscreen) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalIconButton(
                                onClick = { reloadNonce++ }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.reload_artifact)
                                )
                            }
                            FilledTonalIconButton(
                                onClick = { isFullscreen = false }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FullscreenExit,
                                    contentDescription = stringResource(R.string.fullscreen_toggle)
                                )
                            }
                        }
                    }
                } else {
                    ArtifactCodeViewer(
                        code = artifact.htmlCode,
                        isAndroidType = artifact.type == "android",
                        onCopy = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText(artifact.title, artifact.htmlCode))
                            Toast.makeText(
                                context,
                                context.getString(R.string.code_copied),
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onExportHtml = {
                            ArtifactExportHelper.shareArtifactFile(
                                context = context,
                                title = artifact.title,
                                content = artifact.htmlCode
                            )
                        },
                        onExportApkWorkflow = {
                            ArtifactExportHelper.shareArtifactFile(
                                context = context,
                                title = "build_apk_workflow",
                                content = ArtifactExportHelper.GITHUB_APK_WORKFLOW_TEMPLATE,
                                extension = "yml",
                                mimeType = "text/yaml"
                            )
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            if (!isFullscreen) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                ) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp, bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(quickRemixes) { chipText ->
                                Surface(
                                    onClick = { if (!isStreaming) onRemix(chipText) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Text(
                                        text = chipText,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (remixInput.isEmpty()) {
                                        Text(
                                            text = stringResource(R.string.remix_hint),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    BasicTextField(
                                        value = remixInput,
                                        onValueChange = { remixInput = it },
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("remix_input")
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    if (remixInput.isNotBlank() && !isStreaming) {
                                        val msg = remixInput
                                        remixInput = ""
                                        onRemix(msg)
                                    }
                                },
                                shape = CircleShape,
                                color = if (remixInput.isNotBlank() && !isStreaming) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("remix_send_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isStreaming) {
                                        ClaudeSparkMark(size = 20.dp, isAnimating = true)
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Send,
                                            contentDescription = stringResource(R.string.send_message),
                                            tint = if (remixInput.isNotBlank()) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun ArtifactWebView(
    htmlCode: String,
    reloadNonce: Int,
    onConsoleError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(AndroidColor.parseColor("#111111"))
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    builtInZoomControls = false
                    displayZoomControls = false
                    mediaPlaybackRequiresUserGesture = false
                    cacheMode = WebSettings.LOAD_NO_CACHE
                    allowFileAccess = false
                    allowContentAccess = false
                }
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                webViewClient = WebViewClient()
                webChromeClient = object : WebChromeClient() {
                    override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                        if (consoleMessage?.messageLevel() == ConsoleMessage.MessageLevel.ERROR) {
                            onConsoleError(consoleMessage.message().orEmpty())
                        }
                        return super.onConsoleMessage(consoleMessage)
                    }
                }
            }
        },
        update = { webView ->
            val tagKey = "$reloadNonce:${htmlCode.hashCode()}"
            if (webView.tag != tagKey) {
                webView.tag = tagKey
                webView.loadDataWithBaseURL(
                    "https://karya.local/",
                    htmlCode,
                    "text/html",
                    "UTF-8",
                    null
                )
            }
        }
    )
}

@Composable
private fun ArtifactCodeViewer(
    code: String,
    isAndroidType: Boolean,
    onCopy: () -> Unit,
    onExportHtml: () -> Unit,
    onExportApkWorkflow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val vScroll = rememberScrollState()
    val hScroll = rememberScrollState()

    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Text(
            text = code,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = CodeMonoFamily),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(vScroll)
                .horizontalScroll(hScroll)
                .padding(start = 16.dp, end = 16.dp, top = 60.dp, bottom = 16.dp)
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isAndroidType) {
                Surface(
                    onClick = onExportApkWorkflow,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                    shadowElevation = 2.dp,
                    modifier = Modifier.testTag("export_apk_workflow_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Workflow APK",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            Surface(
                onClick = onExportHtml,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                shadowElevation = 2.dp,
                modifier = Modifier.testTag("export_html_code_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = ".HTML",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Surface(
                onClick = onCopy,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shadowElevation = 2.dp,
                modifier = Modifier.testTag("copy_code_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.copy_code),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
