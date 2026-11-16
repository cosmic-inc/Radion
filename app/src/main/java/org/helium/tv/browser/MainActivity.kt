package org.helium.tv.browser

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.helium.tv.browser.adblock.RustAdBlocker
import org.helium.tv.browser.core.BrowserMasterController
import org.helium.tv.browser.core.RadionNativeBridge
import org.helium.tv.browser.input.TvActionListener
import org.helium.tv.browser.input.TvKeyHandler
import org.helium.tv.browser.input.VirtualMouseOverlay
import java.io.ByteArrayInputStream

/**
 * Radion Spatial Super-Browser MainActivity.
 * Hosts the Apple VisionOS Liquid Glass Spatial UI, manages hardware acceleration,
 * applies true Desktop Mode User-Agent & viewport scaling, and exposes the
 * high-performance AndroidBridge to React & JNI native engines.
 */
class MainActivity : AppCompatActivity(), TvActionListener {

    companion object {
        private const val TAG = "RadionMainActivity"
        const val SPATIAL_INDEX_URL = "file:///android_asset/web/index.html"
    }

    private lateinit var rootLayout: FrameLayout
    private lateinit var radionWebView: WebView
    private lateinit var virtualMouseOverlay: VirtualMouseOverlay
    private lateinit var tvKeyHandler: TvKeyHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rootLayout = findViewById(R.id.rootLayout)
        radionWebView = findViewById(R.id.radionWebView)

        // Initialize Virtual Mouse Pointer for Android TV D-Pad physics
        virtualMouseOverlay = VirtualMouseOverlay(this)
        rootLayout.addView(virtualMouseOverlay)
        tvKeyHandler = TvKeyHandler(virtualMouseOverlay, this)

        // Request runtime permissions via BrowserMasterController
        BrowserMasterController.getInstance(this).checkAndRequestPermissions(this, 101)

        setupSpatialWebView()
        radionWebView.loadUrl(SPATIAL_INDEX_URL)
        Log.i(TAG, "Radion Spatial Super-Browser initialized successfully.")
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupSpatialWebView() {
        // Enable GPU hardware compositing
        radionWebView.setLayerType(View.LAYER_TYPE_HARDWARE, null)

        val settings = radionWebView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.allowFileAccess = true
        settings.allowContentAccess = true
        settings.allowFileAccessFromFileURLs = true
        settings.allowUniversalAccessFromFileURLs = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        settings.cacheMode = WebSettings.LOAD_DEFAULT

        // Default to mobile view initially; Desktop Mode will be applied dynamically
        settings.userAgentString = "Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
        settings.useWideViewPort = false
        settings.loadWithOverviewMode = false

        // Register the JavascriptInterface bridge
        radionWebView.addJavascriptInterface(AndroidWebBridge(this, radionWebView), "AndroidBridge")

        radionWebView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                super.onProgressChanged(view, newProgress)
                if (newProgress == 100) {
                    RadionNativeBridge.recordFrame()
                }
            }
        }

        radionWebView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                val url = request?.url?.toString() ?: return null

                // Native Rust AdBlock check
                if (RustAdBlocker.shouldBlockSync(url)) {
                    return WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream(ByteArray(0)))
                }
                return super.shouldInterceptRequest(view, request)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                RadionNativeBridge.recordFrame()
            }
        }
    }

    /**
     * Applies real Desktop Mode User-Agent and viewport scaling to the WebView.
     */
    fun applyDesktopMode(webView: WebView, isDesktop: Boolean) {
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.supportZoom()
        settings.builtInZoomControls = true
        settings.displayZoomControls = false

        if (isDesktop) {
            // Real Windows 11 Chrome 124 Desktop User-Agent
            settings.userAgentString = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            webView.setInitialScale(100)
        } else {
            // Mobile User-Agent
            settings.userAgentString = "Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
            settings.useWideViewPort = false
            settings.loadWithOverviewMode = false
        }
        webView.reload()
    }

    override fun onBackPressed() {
        radionWebView.evaluateJavascript("window.handleAndroidBack ? window.handleAndroidBack() : false") { result ->
            if (result != "true") {
                if (radionWebView.canGoBack()) {
                    radionWebView.goBack()
                } else {
                    super.onBackPressed()
                }
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (event != null && tvKeyHandler.onKeyDown(keyCode, event)) {
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (event != null && tvKeyHandler.onKeyUp(keyCode, event)) {
            return true
        }
        return super.onKeyUp(keyCode, event)
    }

    // --- TvActionListener Interface Implementation ---
    override fun onToggleMousePointer() {
        virtualMouseOverlay.toggleMousePointer()
    }

    override fun onOpenExtensionManager() {
        radionWebView.evaluateJavascript("window.openSubMenu ? window.openSubMenu('extensions') : null", null)
    }

    override fun onToggleAdBlocker() {
        radionWebView.evaluateJavascript("window.toggleAdBlock ? window.toggleAdBlock() : null", null)
    }

    override fun onTogglePipMode() {
        Toast.makeText(this, "Radion Spatial PiP Active", Toast.LENGTH_SHORT).show()
    }

    override fun onOpenMenu() {
        radionWebView.evaluateJavascript("window.openSubMenu ? window.openSubMenu('hub') : null", null)
    }

    override fun onNavigateBack(): Boolean {
        onBackPressed()
        return true
    }

    override fun onMediaKey(keyCode: Int): Boolean {
        return false
    }

    /**
     * JavaScript Bridge exposing native Android, Rust, and C++ capabilities to the React UI.
     */
    inner class AndroidWebBridge(
        private val activity: MainActivity,
        private val webView: WebView
    ) {
        @JavascriptInterface
        fun setDesktopMode(isDesktop: Boolean) {
            activity.runOnUiThread {
                activity.applyDesktopMode(webView, isDesktop)
            }
        }

        @JavascriptInterface
        fun purgeMemoryCache() {
            activity.runOnUiThread {
                BrowserMasterController.getInstance(activity).purgeMemoryCache(webView) {
                    Toast.makeText(activity, "Radion Memory & Native Cache Purged", Toast.LENGTH_SHORT).show()
                }
            }
        }

        @JavascriptInterface
        fun parseInput(input: String, engine: String): String {
            return RadionNativeBridge.parseInputSafe(input, engine)
        }

        @JavascriptInterface
        fun recordFrame() {
            RadionNativeBridge.recordFrame()
        }

        @JavascriptInterface
        fun getFps(): Double {
            return RadionNativeBridge.getCurrentFps()
        }

        @JavascriptInterface
        fun showToast(message: String) {
            activity.runOnUiThread {
                Toast.makeText(activity, message, Toast.LENGTH_SHORT).show()
            }
        }

        @JavascriptInterface
        fun openExternalUrl(url: String) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                activity.startActivity(intent)
            } catch (e: Exception) {
                Log.w(TAG, "Cannot launch external URL: $url", e)
            }
        }
    }
}
