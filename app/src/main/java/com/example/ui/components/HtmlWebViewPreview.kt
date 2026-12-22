package com.example.ui.components

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.engine.HtmlAnalysisResult
import com.example.ui.theme.CodeFontFamily
import kotlinx.coroutines.delay

enum class PreviewPaneMode {
    BROWSER,
    DOM_TREE
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HtmlWebViewPreview(
    htmlCode: String,
    analysisResult: HtmlAnalysisResult,
    modifier: Modifier = Modifier,
    showModeToggle: Boolean = true
) {
    var mode by remember { mutableStateOf(PreviewPaneMode.BROWSER) }
    var refreshNonce by remember { mutableIntStateOf(0) }
    var webViewGeneration by remember { mutableIntStateOf(0) }
    var rendererCrashedCount by remember { mutableIntStateOf(0) }
    var showFallbackNotice by remember { mutableStateOf(false) }
    var lastClickedLink by remember { mutableStateOf<String?>(null) }
    var debouncedHtml by remember { mutableStateOf(htmlCode) }

    // Debounce live typing so rapid keystrokes don't thrash the Chromium renderer process
    LaunchedEffect(htmlCode) {
        if (htmlCode != debouncedHtml) {
            delay(250L)
            debouncedHtml = htmlCode
        }
    }

    val pageTitle = remember(debouncedHtml) {
        val match = Regex("""<title[^>]*>(.*?)</title>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
            .find(debouncedHtml)
        match?.groupValues?.get(1)?.trim()?.takeIf { it.isNotBlank() } ?: "preview.html"
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Browser Chrome Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444))
                    )
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF59E0B))
                    )
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981))
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Text(
                            text = pageTitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = CodeFontFamily),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showModeToggle) {
                        FilterChip(
                            selected = mode == PreviewPaneMode.BROWSER,
                            onClick = { mode = PreviewPaneMode.BROWSER },
                            label = { Text("Preview", style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.Language,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            modifier = Modifier
                                .height(30.dp)
                                .testTag("preview_mode_browser")
                        )
                        Spacer(Modifier.width(4.dp))
                        FilterChip(
                            selected = mode == PreviewPaneMode.DOM_TREE,
                            onClick = { mode = PreviewPaneMode.DOM_TREE },
                            label = { Text("DOM", style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.AccountTree,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            modifier = Modifier
                                .height(30.dp)
                                .testTag("preview_mode_dom")
                        )
                    }
                    IconButton(
                        onClick = {
                            debouncedHtml = htmlCode
                            refreshNonce++
                            if (showFallbackNotice) {
                                showFallbackNotice = false
                                rendererCrashedCount = 0
                                webViewGeneration++
                            }
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("refresh_preview_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Muat ulang preview",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            lastClickedLink?.let { url ->
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Tautan diklik menuju: $url (ditahan agar tetap di preview)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (mode == PreviewPaneMode.BROWSER) {
                if (showFallbackNotice) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Preview browser sempat dihentikan sistem. Tekan tombol di bawah untuk memuat ulang.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    showFallbackNotice = false
                                    rendererCrashedCount = 0
                                    debouncedHtml = htmlCode
                                    webViewGeneration++
                                }
                            ) {
                                Text("Muat Ulang Preview")
                            }
                        }
                    }
                } else {
                    key(webViewGeneration) {
                        AndroidView(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .background(Color.White)
                                .testTag("html_webview_preview"),
                            factory = { context ->
                                WebView(context).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    settings.javaScriptEnabled = true
                                    settings.allowFileAccess = false
                                    settings.allowContentAccess = false
                                    settings.domStorageEnabled = false
                                    settings.cacheMode = WebSettings.LOAD_NO_CACHE
                                    settings.loadsImagesAutomatically = true
                                    webViewClient = object : WebViewClient() {
                                        override fun shouldOverrideUrlLoading(
                                            view: WebView?,
                                            request: WebResourceRequest?
                                        ): Boolean {
                                            lastClickedLink = request?.url?.toString()
                                            return true
                                        }

                                        override fun onRenderProcessGone(
                                            view: WebView?,
                                            detail: RenderProcessGoneDetail?
                                        ): Boolean {
                                            destroyWebViewSafely(view)
                                            rendererCrashedCount += 1
                                            if (rendererCrashedCount <= 2) {
                                                // Recreate a fresh WebView cleanly without crashing the app
                                                webViewGeneration += 1
                                            } else {
                                                // Avoid infinite restart loops if system is critically low on RAM
                                                showFallbackNotice = true
                                            }
                                            return true
                                        }
                                    }
                                }
                            },
                            update = { webView ->
                                val tagKey = "$debouncedHtml#$refreshNonce"
                                if (webView.tag != tagKey) {
                                    webView.tag = tagKey
                                    webView.loadDataWithBaseURL(
                                        "https://kodinghtml.local/",
                                        debouncedHtml,
                                        "text/html",
                                        "UTF-8",
                                        null
                                    )
                                }
                            },
                            onRelease = { webView ->
                                destroyWebViewSafely(webView)
                            }
                        )
                    }
                }
            } else {
                DomTreeView(
                    nodes = analysisResult.domRoots,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }
    }
}

private fun destroyWebViewSafely(webView: WebView?) {
    if (webView == null) return
    runCatching {
        webView.stopLoading()
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.clearHistory()
        webView.removeAllViews()
        webView.destroy()
    }
}
