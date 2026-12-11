package com.space.fandroid.ui.reader

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.HapticFeedbackConstants
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewAssetLoader
import com.space.fandroid.data.preferences.ReaderFontFamily
import com.space.fandroid.data.preferences.ReaderSettings
import com.space.fandroid.data.preferences.ReaderTheme
import com.space.fandroid.data.text.WikiLinkResolver
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileInputStream
import java.net.URLDecoder
import android.webkit.MimeTypeMap

private const val ASSET_ORIGIN_HOST = "appassets.androidplatform.net"
private const val ASSET_BASE_URL = "https://$ASSET_ORIGIN_HOST/assets/"

@Stable
class WebViewReaderController {
    internal var webView: WebView? = null

    fun scrollToHeading(headingId: String) {
        val target = webView ?: return
        val quotedId = JSONObject.quote(headingId)
        target.evaluateJavascript(
            "window.VnoiReader && window.VnoiReader.scrollToHeading($quotedId);",
            null,
        )
    }

    fun scrollToRatio(ratio: Float) {
        val target = webView ?: return
        val clamped = ratio.coerceIn(0f, 1f)
        target.evaluateJavascript(
            "window.VnoiReader && window.VnoiReader.scrollToRatio($clamped);",
            null,
        )
    }
}

@Composable
fun rememberWebViewReaderController(): WebViewReaderController {
    return remember { WebViewReaderController() }
}

fun resolveReaderThemeName(theme: ReaderTheme, isSystemDark: Boolean): String = when (theme) {
    ReaderTheme.SYSTEM -> if (isSystemDark) "dark" else "light"
    ReaderTheme.LIGHT -> "light"
    ReaderTheme.SEPIA -> "sepia"
    ReaderTheme.DARK -> "dark"
    ReaderTheme.AMOLED -> "amoled"
}

fun readerBackgroundColorInt(theme: ReaderTheme, isSystemDark: Boolean): Int =
    when (resolveReaderThemeName(theme, isSystemDark)) {
        "sepia" -> 0xFFF4ECD8.toInt()
        "dark" -> 0xFF11161F.toInt()
        "amoled" -> 0xFF000000.toInt()
        else -> 0xFFFFFFFF.toInt()
    }

fun buildReaderStyleJson(
    settings: ReaderSettings,
    isSystemDark: Boolean,
    topPaddingDp: Int,
    bottomPaddingDp: Int,
    leftPaddingDp: Int = 0,
    rightPaddingDp: Int = 0,
): String {
    val cssFontFamily = when (settings.fontFamily) {
        ReaderFontFamily.SANS ->
            "-apple-system, BlinkMacSystemFont, \"Segoe UI\", Roboto, \"Noto Sans\", sans-serif"
        ReaderFontFamily.SERIF ->
            "Georgia, \"Noto Serif\", \"Times New Roman\", serif"
    }
    return JSONObject().apply {
        put("theme", resolveReaderThemeName(settings.theme, isSystemDark))
        put("fontSize", settings.fontSizeSp)
        put("fontFamily", cssFontFamily)
        put("lineHeight", settings.lineHeightScale.toDouble())
        put("safeTop", topPaddingDp.coerceAtLeast(0))
        put("safeBottom", bottomPaddingDp.coerceAtLeast(0))
        put("safeLeft", leftPaddingDp.coerceAtLeast(0))
        put("safeRight", rightPaddingDp.coerceAtLeast(0))
    }.toString()
}

private class ReaderBridgeCallbacks {
    var onCopyCode: (String) -> Unit = {}
    var onScrollProgress: (Float, Boolean) -> Unit = { _, _ -> }
    var onActiveHeading: (String) -> Unit = {}
    var onOpenImage: (String, String) -> Unit = { _, _ -> }
    var onContentTap: () -> Unit = {}
    var onOpenInternalArticle: (String, String?) -> Unit = { _, _ -> }
    var onPageLoaded: (WebView, String?) -> Unit = { _, _ -> }
}

private class VnoiAndroidJsBridge(
    private val context: Context,
    private val webView: WebView,
    private val mainHandler: Handler,
    private val callbacks: ReaderBridgeCallbacks,
) {
    @JavascriptInterface
    fun copyCode(code: String) {
        mainHandler.post {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("Self-Study Code", code))
            webView.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
            callbacks.onCopyCode(code)
        }
    }

    @JavascriptInterface
    fun onScrollProgress(ratio: Float, scrollingDown: Boolean) {
        mainHandler.post {
            callbacks.onScrollProgress(ratio, scrollingDown)
        }
    }

    @JavascriptInterface
    fun onActiveHeading(headingId: String) {
        mainHandler.post {
            callbacks.onActiveHeading(headingId)
        }
    }

    @JavascriptInterface
    fun openImage(assetUrl: String, alt: String) {
        mainHandler.post {
            callbacks.onOpenImage(assetUrl, alt)
        }
    }

    @JavascriptInterface
    fun onContentTap() {
        mainHandler.post {
            callbacks.onContentTap()
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun OfflineWikiWebView(
    slug: String,
    htmlAssetPath: String,
    readerSettings: ReaderSettings,
    isSystemDark: Boolean,
    topPaddingDp: Int,
    bottomPaddingDp: Int,
    leftPaddingDp: Int = 0,
    rightPaddingDp: Int = 0,
    controller: WebViewReaderController,
    resolveInitialRestore: () -> InitialRestoreTarget,
    onScrollProgress: (ratio: Float, scrollingDown: Boolean) -> Unit,
    onActiveHeading: (String) -> Unit,
    onOpenImage: (assetUrl: String, alt: String) -> Unit,
    onContentTap: () -> Unit,
    onCodeCopied: () -> Unit,
    onOpenInternalArticle: (slug: String, anchor: String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    val styleJson = remember(
        readerSettings,
        isSystemDark,
        topPaddingDp,
        bottomPaddingDp,
        leftPaddingDp,
        rightPaddingDp,
    ) {
        buildReaderStyleJson(
            settings = readerSettings,
            isSystemDark = isSystemDark,
            topPaddingDp = topPaddingDp,
            bottomPaddingDp = bottomPaddingDp,
            leftPaddingDp = leftPaddingDp,
            rightPaddingDp = rightPaddingDp,
        )
    }
    val bgColorInt = remember(readerSettings.theme, isSystemDark) {
        readerBackgroundColorInt(readerSettings.theme, isSystemDark)
    }
    val currentStyleJson by rememberUpdatedState(styleJson)
    val currentSlug by rememberUpdatedState(slug)
    val currentResolveInitialRestore by rememberUpdatedState(resolveInitialRestore)
    val currentController by rememberUpdatedState(controller)

    val callbacks = remember { ReaderBridgeCallbacks() }
    callbacks.onCopyCode = { onCodeCopied() }
    callbacks.onScrollProgress = onScrollProgress
    callbacks.onActiveHeading = onActiveHeading
    callbacks.onOpenImage = onOpenImage
    callbacks.onContentTap = onContentTap
    callbacks.onOpenInternalArticle = onOpenInternalArticle

    val assetLoader = remember(context) {
        WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", DownloadedOrAssetPathHandler(context))
            .build()
    }

    val webView = remember(context) {
        WebView(context).apply {
            setBackgroundColor(bgColorInt)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER

            settings.apply {
                javaScriptEnabled = true
                builtInZoomControls = true
                displayZoomControls = false
                setSupportZoom(true)
                allowFileAccess = false
                allowContentAccess = false
                domStorageEnabled = false
                // CRITICAL: never set blockNetworkLoads = true because WebViewAssetLoader
                // serves from https://appassets.androidplatform.net/assets/.
            }

            addJavascriptInterface(
                VnoiAndroidJsBridge(
                    context = context,
                    webView = this,
                    mainHandler = mainHandler,
                    callbacks = callbacks,
                ),
                "AndroidBridge",
            )

            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?,
                ): WebResourceResponse {
                    val url = request?.url ?: return offlineForbiddenResponse()
                    return if (url.host == ASSET_ORIGIN_HOST) {
                        assetLoader.shouldInterceptRequest(url) ?: offlineNotFoundResponse()
                    } else {
                        offlineForbiddenResponse()
                    }
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?,
                ): Boolean {
                    val uri = request?.url ?: return true
                    val urlString = uri.toString()

                    val parsedLink = WikiLinkResolver.parseArticleUri(urlString)
                    if (parsedLink != null) {
                        if (parsedLink.slug == currentSlug && !parsedLink.anchor.isNullOrBlank()) {
                            currentController.scrollToHeading(parsedLink.anchor)
                        } else {
                            callbacks.onOpenInternalArticle(parsedLink.slug, parsedLink.anchor)
                        }
                        return true
                    }

                    val scheme = uri.scheme?.lowercase()
                    if (scheme == "http" || scheme == "https") {
                        if (uri.host == ASSET_ORIGIN_HOST) {
                            // Allow in-page #anchor navigation within the loaded article.
                            return false
                        }
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }
                        return true
                    }

                    runCatching {
                        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    }
                    return true
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    if (view != null && url != null && url != "about:blank") {
                        callbacks.onPageLoaded(view, url)
                    }
                }
            }
        }
    }

    callbacks.onPageLoaded = { view, _ ->
        val quotedStyle = JSONObject.quote(currentStyleJson)
        val restoreScript = when (val target = currentResolveInitialRestore()) {
            is InitialRestoreTarget.Heading -> {
                val quotedHeading = JSONObject.quote(target.headingId)
                "window.requestAnimationFrame(function() { window.requestAnimationFrame(function() { window.VnoiReader.scrollToHeading($quotedHeading); }); });"
            }
            is InitialRestoreTarget.Ratio -> {
                val clamped = target.ratio.coerceIn(0f, 1f)
                "window.requestAnimationFrame(function() { window.requestAnimationFrame(function() { window.VnoiReader.scrollToRatio($clamped); }); });"
            }
            InitialRestoreTarget.None -> ""
        }
        view.evaluateJavascript(
            """
            (function() {
              if (window.VnoiReader) {
                window.VnoiReader.applyStyle($quotedStyle);
                $restoreScript
              }
            })();
            """.trimIndent(),
            null,
        )
    }

    controller.webView = webView

    val targetUrl = remember(htmlAssetPath) {
        "$ASSET_BASE_URL${htmlAssetPath.trimStart('/')}"
    }

    LaunchedEffect(targetUrl) {
        if (webView.url != targetUrl) {
            webView.loadUrl(targetUrl)
        }
    }

    LaunchedEffect(bgColorInt) {
        webView.setBackgroundColor(bgColorInt)
    }

    LaunchedEffect(styleJson) {
        val quotedStyle = JSONObject.quote(styleJson)
        webView.evaluateJavascript(
            "window.VnoiReader && window.VnoiReader.applyStyle($quotedStyle);",
            null,
        )
    }

    DisposableEffect(webView) {
        onDispose {
            if (controller.webView === webView) {
                controller.webView = null
            }
            mainHandler.removeCallbacksAndMessages(null)
            webView.removeJavascriptInterface("AndroidBridge")
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.clearHistory()
            webView.removeAllViews()
            webView.destroy()
        }
    }

    AndroidView(
        factory = { webView },
        modifier = modifier,
    )
}

/**
 * Serves `/assets/wiki/...` from the downloaded content pack
 * (`filesDir/wiki/...`) when present, falling back to bundled APK assets
 * (reader shell + KaTeX vendor, and legacy full bundles). Article HTML uses
 * absolute `/assets/wiki/...` URLs, so no markup changes are needed.
 */
private class DownloadedOrAssetPathHandler(context: Context) : WebViewAssetLoader.PathHandler {
    private val appContext = context.applicationContext
    private val assetsHandler = WebViewAssetLoader.AssetsPathHandler(appContext)

    override fun handle(path: String): WebResourceResponse? {
        val relative = runCatching { URLDecoder.decode(path, "UTF-8") }
            .getOrDefault(path)
            .trimStart('/')
        val segments = relative.split('/')
        if (segments.none { it == ".." || it == "." } && relative.isNotBlank()) {
            val file = File(appContext.filesDir, relative)
            if (file.isFile) {
                val mime = MimeTypeMap.getSingleton()
                    .getMimeTypeFromExtension(file.extension.lowercase())
                    ?: "application/octet-stream"
                return WebResourceResponse(mime, "utf-8", FileInputStream(file))
            }
        }
        return assetsHandler.handle(path)
    }
}

private fun offlineForbiddenResponse(): WebResourceResponse = WebResourceResponse(
    "text/plain",
    "utf-8",
    403,
    "Offline Only",
    emptyMap(),
    ByteArrayInputStream(ByteArray(0)),
)

private fun offlineNotFoundResponse(): WebResourceResponse = WebResourceResponse(
    "text/plain",
    "utf-8",
    404,
    "Not Found",
    emptyMap(),
    ByteArrayInputStream(ByteArray(0)),
)
