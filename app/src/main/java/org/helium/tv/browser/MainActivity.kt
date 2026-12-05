package org.helium.tv.browser

import android.app.Activity
import android.app.UiModeManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.KeyEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.helium.tv.browser.engine.GeckoEngineManager
import org.helium.tv.browser.search.SearchSuggestionService
import org.helium.tv.browser.ui.components.ContextMenuSheet
import org.helium.tv.browser.ui.components.VirtualMouseController
import org.helium.tv.browser.ui.dialogs.AppUiMode
import org.helium.tv.browser.ui.dialogs.BookmarksDialog
import org.helium.tv.browser.ui.dialogs.DownloadsDialog
import org.helium.tv.browser.ui.dialogs.HistoryDialog
import org.helium.tv.browser.ui.dialogs.SettingsDialog
import org.helium.tv.browser.ui.dialogs.TabsDialog
import org.helium.tv.browser.ui.mobile.MobileBrowsingScreen
import org.helium.tv.browser.ui.mobile.MobileHomeScreen
import org.helium.tv.browser.ui.tv.TvBrowsingScreen
import org.helium.tv.browser.ui.tv.TvHomeScreen

class MainActivity : ComponentActivity() {

    private lateinit var geckoEngine: GeckoEngineManager
    private val virtualMouse = VirtualMouseController()
    private var showSmartBackBar by mutableStateOf(false)

    // Voice Search Launcher
    private var onVoiceSearchResult: ((String) -> Unit)? = null
    private val voiceSearchLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                onVoiceSearchResult?.invoke(spokenText)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        geckoEngine = GeckoEngineManager.getInstance(this)

        // Handle HTML5 Video Fullscreen toggle
        geckoEngine.onFullScreenChange = { isFullScreen ->
            runOnUiThread {
                setSystemBarsVisibility(!isFullScreen)
            }
        }

        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF0F1117)
            ) {
                RadionAppRoot(
                    engine = geckoEngine,
                    virtualMouse = virtualMouse,
                    showSmartBackBar = showSmartBackBar,
                    onDismissSmartBackBar = { showSmartBackBar = false },
                    onVoiceSearch = { onResult ->
                        launchVoiceSearch(onResult)
                    }
                )
            }
        }
    }

    private fun launchVoiceSearch(onResult: (String) -> Unit) {
        onVoiceSearchResult = onResult
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_WEB_SEARCH
                )
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Search with Radion...")
            }
            voiceSearchLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Voice search not available on this device", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setSystemBarsVisibility(visible: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let { controller ->
                if (visible) {
                    controller.show(WindowInsets.Type.systemBars())
                } else {
                    controller.hide(WindowInsets.Type.systemBars())
                    controller.systemBarsBehavior =
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                }
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = if (visible) {
                View.SYSTEM_UI_FLAG_VISIBLE
            } else {
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            }
        }
    }

    // Android TV Remote Key Handling
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        // TV Remote Dedicated Shortcuts
        when (keyCode) {
            // GREEN button -> Toggle Virtual Mouse Pointer Mode
            KeyEvent.KEYCODE_PROG_GREEN -> {
                val active = virtualMouse.toggle()
                Toast.makeText(this, if (active) "Virtual Mouse Active" else "D-Pad Mode", Toast.LENGTH_SHORT).show()
                return true
            }

            // RED button -> Quick Tabs
            KeyEvent.KEYCODE_PROG_RED -> {
                return true
            }

            // YELLOW button -> Quick Bookmarks
            KeyEvent.KEYCODE_PROG_YELLOW -> {
                return true
            }

            // BACK button
            KeyEvent.KEYCODE_BACK -> {
                val activeTab = geckoEngine.activeTab.value
                if (activeTab != null && activeTab.url.isNotBlank()) {
                    // Smart Back Button: Pop up bottom action bar
                    if (!showSmartBackBar) {
                        showSmartBackBar = true
                        return true
                    } else {
                        showSmartBackBar = false
                        return true
                    }
                }
            }
        }

        // Virtual Mouse navigation
        if (virtualMouse.isEnabled && virtualMouse.handleKeyDown(keyCode)) {
            return true
        }

        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (virtualMouse.isEnabled && virtualMouse.handleKeyUp(keyCode)) {
            return true
        }
        return super.onKeyUp(keyCode, event)
    }
}

@Composable
fun RadionAppRoot(
    engine: GeckoEngineManager,
    virtualMouse: VirtualMouseController,
    showSmartBackBar: Boolean,
    onDismissSmartBackBar: () -> Unit,
    onVoiceSearch: ((String) -> Unit) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    // UI Mode auto-detection
    var userUiMode by remember { mutableStateOf(AppUiMode.AUTO) }

    val isTvDevice = remember {
        val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
        val isTelevision = uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
        val hasLeanback = context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
        val hasTouch = context.packageManager.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN)
        isTelevision || hasLeanback || !hasTouch
    }

    val isTvActive = when (userUiMode) {
        AppUiMode.AUTO -> isTvDevice
        AppUiMode.TV -> true
        AppUiMode.MOBILE -> false
    }

    // Dialog States
    var showTabsDialog by remember { mutableStateOf(false) }
    var showBookmarksDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var showDownloadsDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var lastBackPressTime by remember { mutableStateOf(0L) }

    val activeTab = engine.activeTab.value
    val contextMenu = engine.contextMenuData.value

    // Rock-solid Back Button Handling
    BackHandler {
        when {
            contextMenu != null -> engine.dismissContextMenu()
            showSettingsDialog -> showSettingsDialog = false
            showTabsDialog -> showTabsDialog = false
            showBookmarksDialog -> showBookmarksDialog = false
            showHistoryDialog -> showHistoryDialog = false
            showDownloadsDialog -> showDownloadsDialog = false
            showSmartBackBar -> onDismissSmartBackBar()
            activeTab != null && activeTab.canGoBack -> activeTab.session.goBack()
            activeTab != null && activeTab.url.isNotBlank() -> activeTab.url = ""
            else -> {
                val now = System.currentTimeMillis()
                if (now - lastBackPressTime < 2000L) {
                    (context as? Activity)?.finish()
                } else {
                    lastBackPressTime = now
                    Toast.makeText(context, "Press back again to exit", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    if (isTvActive) {
        // ANDROID TV UI
        if (activeTab != null && activeTab.url.isNotBlank()) {
            TvBrowsingScreen(
                tab = activeTab,
                engine = engine,
                virtualMouse = virtualMouse,
                showSmartBackBar = showSmartBackBar,
                onDismissSmartBackBar = onDismissSmartBackBar,
                onHome = {
                    activeTab.url = ""
                },
                onOpenTabs = { showTabsDialog = true },
                onOpenBookmarks = { showBookmarksDialog = true },
                onOpenDownloads = { showDownloadsDialog = true },
                onOpenHistory = { showHistoryDialog = true },
                onOpenSettings = { showSettingsDialog = true }
            )
        } else {
            TvHomeScreen(
                onNavigateUrl = { targetUrl ->
                    if (activeTab != null) {
                        if (!activeTab.session.isOpen) activeTab.session.open(engine.runtime)
                        activeTab.url = targetUrl
                        activeTab.session.loadUri(targetUrl)
                    } else {
                        engine.createTab(url = targetUrl)
                    }
                },
                onVoiceSearchRequest = {
                    onVoiceSearch { spoken ->
                        val url = SearchSuggestionService.resolveUrl(spoken)
                        if (activeTab != null) {
                            activeTab.url = url
                            activeTab.session.loadUri(url)
                        } else {
                            engine.createTab(url = url)
                        }
                    }
                }
            )
        }
    } else {
        // MOBILE UI
        if (activeTab != null && activeTab.url.isNotBlank()) {
            MobileBrowsingScreen(
                tab = activeTab,
                engine = engine,
                onHome = {
                    activeTab.url = ""
                },
                onOpenTabs = { showTabsDialog = true },
                onOpenSettings = { showSettingsDialog = true },
                onOpenBookmarks = { showBookmarksDialog = true },
                onOpenHistory = { showHistoryDialog = true },
                onOpenDownloads = { showDownloadsDialog = true }
            )
        } else {
            MobileHomeScreen(
                onNavigateUrl = { targetUrl ->
                    if (activeTab != null) {
                        if (!activeTab.session.isOpen) activeTab.session.open(engine.runtime)
                        activeTab.url = targetUrl
                        activeTab.session.loadUri(targetUrl)
                    } else {
                        engine.createTab(url = targetUrl)
                    }
                },
                onVoiceSearchRequest = {
                    onVoiceSearch { spoken ->
                        val url = SearchSuggestionService.resolveUrl(spoken)
                        if (activeTab != null) {
                            activeTab.url = url
                            activeTab.session.loadUri(url)
                        } else {
                            engine.createTab(url = url)
                        }
                    }
                },
                onOpenSettings = { showSettingsDialog = true }
            )
        }
    }

    // Modal Dialogs
    if (showTabsDialog) {
        TabsDialog(
            engine = engine,
            onDismiss = { showTabsDialog = false },
            onOpenUrl = { url ->
                val tab = engine.activeTab.value ?: engine.createTab(url = url)
                tab.url = url
                tab.session.loadUri(url)
            }
        )
    }

    if (showBookmarksDialog) {
        BookmarksDialog(
            onDismiss = { showBookmarksDialog = false },
            onSelectBookmark = { url ->
                val tab = engine.activeTab.value ?: engine.createTab(url = url)
                tab.url = url
                tab.session.loadUri(url)
            }
        )
    }

    if (showHistoryDialog) {
        HistoryDialog(
            onDismiss = { showHistoryDialog = false },
            onSelectHistory = { url ->
                val tab = engine.activeTab.value ?: engine.createTab(url = url)
                tab.url = url
                tab.session.loadUri(url)
            }
        )
    }

    if (showDownloadsDialog) {
        DownloadsDialog(
            onDismiss = { showDownloadsDialog = false }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            currentUiMode = userUiMode,
            onSelectUiMode = { mode -> userUiMode = mode },
            engine = engine,
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (contextMenu != null) {
        ContextMenuSheet(
            data = contextMenu,
            engine = engine,
            onDismiss = { engine.dismissContextMenu() }
        )
    }
}
