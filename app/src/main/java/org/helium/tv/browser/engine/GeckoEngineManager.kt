package org.helium.tv.browser.engine

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.webkit.URLUtil
import android.widget.Toast
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.helium.tv.browser.core.RadionRustCore
import org.helium.tv.browser.data.DownloadEntity
import org.helium.tv.browser.data.HistoryEntity
import org.helium.tv.browser.data.RadionDatabase
import org.helium.tv.browser.data.SettingsManager
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.ContentBlocking
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.StorageController
import org.mozilla.geckoview.WebRequestError
import org.mozilla.geckoview.WebResponse
import java.util.UUID

data class ContextMenuData(
    val linkUri: String?,
    val srcUri: String?,
    val title: String?,
    val altText: String?,
    val elementType: Int
)

class GeckoEngineManager private constructor(private val context: Context) {

    companion object {
        private const val TAG = "GeckoEngineManager"

        @Volatile
        private var instance: GeckoEngineManager? = null

        fun getInstance(context: Context): GeckoEngineManager {
            return instance ?: synchronized(this) {
                instance ?: GeckoEngineManager(context.applicationContext).also { instance = it }
            }
        }
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private val settingsManager = SettingsManager.getInstance(context)
    private var _runtime: GeckoRuntime? = null

    val runtime: GeckoRuntime
        get() {
            return _runtime ?: synchronized(this) {
                _runtime ?: try {
                    val cookieBehavior = if (settingsManager.blockThirdPartyCookies) {
                        ContentBlocking.CookieBehavior.ACCEPT_NON_TRACKERS
                    } else {
                        ContentBlocking.CookieBehavior.ACCEPT_ALL
                    }

                    val cbSettings = ContentBlocking.Settings.Builder()
                        .cookieBehavior(cookieBehavior)
                        .antiTracking(
                            if (settingsManager.adBlockEnabled) {
                                ContentBlocking.AntiTracking.DEFAULT
                            } else {
                                ContentBlocking.AntiTracking.NONE
                            }
                        )
                        .build()

                    val settings = GeckoRuntimeSettings.Builder()
                        .aboutConfigEnabled(false)
                        .javaScriptEnabled(settingsManager.javascriptEnabled)
                        .contentBlocking(cbSettings)
                        .fontSizeFactor(settingsManager.textZoomPercent / 100f)
                        .preferredColorScheme(
                            if (settingsManager.forceDarkWebsites) {
                                GeckoRuntimeSettings.COLOR_SCHEME_DARK
                            } else {
                                GeckoRuntimeSettings.COLOR_SCHEME_SYSTEM
                            }
                        )
                        .build()

                    GeckoRuntime.create(context, settings).also { rt ->
                        _runtime = rt
                        RadionRustCore.engineInfo()
                        try {
                            rt.webExtensionController
                                .ensureBuiltIn(
                                    "resource://android/assets/extensions/radion_core/",
                                    "radion-core@cosmic-inc.org"
                                )
                                .accept(
                                    { ext -> Log.i(TAG, "Radion WebExtension installed: ${ext?.id}") },
                                    { err -> Log.w(TAG, "Radion WebExtension non-fatal: $err") }
                                )
                        } catch (t: Throwable) {
                            Log.w(TAG, "Non-fatal error loading WebExtension", t)
                        }
                    }
                } catch (e: Throwable) {
                    Log.w(TAG, "GeckoRuntime.create failed, falling back to GeckoRuntime.getDefault", e)
                    GeckoRuntime.getDefault(context).also { _runtime = it }
                }
            }
        }

    val tabs = mutableStateListOf<RadionTab>()
    val activeTab = mutableStateOf<RadionTab?>(null)
    val contextMenuData = mutableStateOf<ContextMenuData?>(null)

    // Fullscreen video listener for HTML5 video playback
    var onFullScreenChange: ((Boolean) -> Unit)? = null

    fun warmUp() {
        val rt = runtime
        Log.i(TAG, "GeckoRuntime initialized successfully: $rt")
    }

    fun applyRuntimeSettings() {
        try {
            val rt = runtime
            rt.settings.javaScriptEnabled = settingsManager.javascriptEnabled
            rt.settings.fontSizeFactor = settingsManager.textZoomPercent / 100f
            rt.settings.preferredColorScheme = if (settingsManager.forceDarkWebsites) {
                GeckoRuntimeSettings.COLOR_SCHEME_DARK
            } else {
                GeckoRuntimeSettings.COLOR_SCHEME_SYSTEM
            }
            rt.settings.contentBlocking.setCookieBehavior(
                if (settingsManager.blockThirdPartyCookies) {
                    ContentBlocking.CookieBehavior.ACCEPT_NON_TRACKERS
                } else {
                    ContentBlocking.CookieBehavior.ACCEPT_ALL
                }
            )

            // Update existing tabs' session settings
            tabs.forEach { tab ->
                val effectiveDesktop = tab.isDesktop || settingsManager.globalDesktopMode
                tab.session.settings.allowJavascript = settingsManager.javascriptEnabled
                tab.session.settings.useTrackingProtection = settingsManager.adBlockEnabled
                tab.session.settings.userAgentOverride = settingsManager.effectiveUserAgent(effectiveDesktop)
                tab.session.settings.viewportMode = if (effectiveDesktop) {
                    GeckoSessionSettings.VIEWPORT_MODE_DESKTOP
                } else {
                    GeckoSessionSettings.VIEWPORT_MODE_MOBILE
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Non-fatal error applying runtime settings", t)
        }
    }

    fun clearBrowsingData(
        clearCache: Boolean,
        clearCookies: Boolean,
        clearHistory: Boolean
    ) {
        try {
            var flags = 0L
            if (clearCache) {
                flags = flags or StorageController.ClearFlags.ALL_CACHES
            }
            if (clearCookies) {
                flags = flags or StorageController.ClearFlags.COOKIES or StorageController.ClearFlags.SITE_DATA
            }
            if (flags != 0L) {
                runtime.storageController.clearData(flags)
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Error clearing GeckoView storage", t)
        }

        if (clearHistory) {
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    RadionDatabase.getInstance(context).historyDao().clearAll()
                }
            }
        }
    }

    fun dismissContextMenu() {
        contextMenuData.value = null
    }

    fun createTab(
        url: String = "",
        isIncognito: Boolean = false,
        isDesktop: Boolean = settingsManager.globalDesktopMode,
        selectTab: Boolean = true
    ): RadionTab {
        val tabId = UUID.randomUUID().toString()
        val sessionSettings = GeckoSessionSettings.Builder()
            .usePrivateMode(isIncognito)
            .useTrackingProtection(settingsManager.adBlockEnabled)
            .allowJavascript(settingsManager.javascriptEnabled)
            .userAgentOverride(settingsManager.effectiveUserAgent(isDesktop))
            .userAgentMode(
                if (isDesktop) GeckoSessionSettings.USER_AGENT_MODE_DESKTOP
                else GeckoSessionSettings.USER_AGENT_MODE_MOBILE
            )
            .viewportMode(
                if (isDesktop) GeckoSessionSettings.VIEWPORT_MODE_DESKTOP
                else GeckoSessionSettings.VIEWPORT_MODE_MOBILE
            )
            .build()

        val session = GeckoSession(sessionSettings)
        val tab = RadionTab(
            id = tabId,
            session = session,
            initialTitle = if (url.isBlank()) "Start Page" else url,
            initialUrl = url,
            isIncognito = isIncognito,
            initialDesktop = isDesktop
        )

        attachDelegates(session, tab, isIncognito)

        if (!session.isOpen) {
            session.open(runtime)
        }

        if (url.isNotBlank()) {
            session.loadUri(url)
        }

        tabs.add(tab)
        if (selectTab || activeTab.value == null) {
            activeTab.value = tab
        }
        return tab
    }

    private fun attachDelegates(
        session: GeckoSession,
        tab: RadionTab,
        isIncognito: Boolean
    ) {
        session.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(s: GeckoSession, newUrl: String) {
                mainHandler.post {
                    tab.isLoading = true
                    tab.progress = 10
                }
            }

            override fun onPageStop(s: GeckoSession, success: Boolean) {
                mainHandler.post {
                    tab.isLoading = false
                    tab.progress = 100
                }
            }

            override fun onProgressChange(s: GeckoSession, progress: Int) {
                mainHandler.post {
                    tab.progress = progress
                    tab.isLoading = progress in 1..99
                }
            }

            override fun onSecurityChange(
                s: GeckoSession,
                securityInfo: GeckoSession.ProgressDelegate.SecurityInformation
            ) {}
        }

        session.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onLocationChange(
                s: GeckoSession,
                newUrl: String?,
                perms: MutableList<GeckoSession.PermissionDelegate.ContentPermission>
            ) {
                if (!newUrl.isNullOrBlank()) {
                    mainHandler.post {
                        tab.url = newUrl
                    }
                    if (!isIncognito && !newUrl.startsWith("resource://")) {
                        CoroutineScope(Dispatchers.IO).launch {
                            runCatching {
                                RadionDatabase.getInstance(context).historyDao().insert(
                                    HistoryEntity(
                                        title = tab.title.ifBlank { newUrl },
                                        url = newUrl
                                    )
                                )
                            }
                        }
                    }
                }
            }

            override fun onCanGoBack(s: GeckoSession, canGoBack: Boolean) {
                mainHandler.post { tab.canGoBack = canGoBack }
            }

            override fun onCanGoForward(s: GeckoSession, canGoForward: Boolean) {
                mainHandler.post { tab.canGoForward = canGoForward }
            }

            override fun onLoadRequest(
                s: GeckoSession,
                request: GeckoSession.NavigationDelegate.LoadRequest
            ): GeckoResult<AllowOrDeny> {
                if (settingsManager.adBlockEnabled &&
                    (request.isRedirect || request.target == GeckoSession.NavigationDelegate.TARGET_WINDOW_CURRENT)
                ) {
                    if (RadionRustCore.shouldBlockUrl(request.uri)) {
                        Log.d(TAG, "Rust Core blocked tracker/ad: ${request.uri}")
                        return GeckoResult.fromValue(AllowOrDeny.DENY)
                    }
                }
                return GeckoResult.fromValue(AllowOrDeny.ALLOW)
            }

            override fun onNewSession(
                s: GeckoSession,
                uri: String
            ): GeckoResult<GeckoSession> {
                if (settingsManager.popupBlockerEnabled && uri.startsWith("about:blank")) {
                    return GeckoResult.fromValue(null)
                }
                val newSession = GeckoSession(s.settings)
                val newTab = RadionTab(
                    id = UUID.randomUUID().toString(),
                    session = newSession,
                    initialTitle = uri,
                    initialUrl = uri,
                    isIncognito = isIncognito,
                    initialDesktop = tab.isDesktop
                )
                attachDelegates(newSession, newTab, isIncognito)
                mainHandler.post {
                    tabs.add(newTab)
                    activeTab.value = newTab
                }
                return GeckoResult.fromValue(newSession)
            }

            override fun onLoadError(
                s: GeckoSession,
                uri: String?,
                error: WebRequestError
            ): GeckoResult<String> {
                Log.w(TAG, "Load error (${error.code}) for $uri")
                return GeckoResult.fromValue("resource://android/assets/pages/radion_error.html")
            }
        }

        session.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onTitleChange(s: GeckoSession, title: String?) {
                if (!title.isNullOrBlank()) {
                    mainHandler.post { tab.title = title }
                }
            }

            override fun onFullScreen(s: GeckoSession, fullScreen: Boolean) {
                mainHandler.post { onFullScreenChange?.invoke(fullScreen) }
            }

            override fun onContextMenu(
                s: GeckoSession,
                screenX: Int,
                screenY: Int,
                element: GeckoSession.ContentDelegate.ContextElement
            ) {
                try {
                    val hasLink = !element.linkUri.isNullOrBlank()
                    val hasSrc = !element.srcUri.isNullOrBlank()
                    if (hasLink || hasSrc) {
                        mainHandler.post {
                            contextMenuData.value = ContextMenuData(
                                linkUri = element.linkUri,
                                srcUri = element.srcUri,
                                title = element.title,
                                altText = element.altText,
                                elementType = element.type
                            )
                        }
                    }
                } catch (t: Throwable) {
                    Log.w(TAG, "Error handling onContextMenu", t)
                }
            }

            override fun onExternalResponse(s: GeckoSession, response: WebResponse) {
                try {
                    val downloadUrl = response.uri
                    val contentDisposition = response.headers["content-disposition"]
                    val mimeType = response.headers["content-type"]
                    val fileName = URLUtil.guessFileName(downloadUrl, contentDisposition, mimeType)

                    mainHandler.post {
                        try {
                            val request = DownloadManager.Request(Uri.parse(downloadUrl)).apply {
                                setTitle(fileName)
                                setDescription("Downloading via Radion")
                                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                                setAllowedOverMetered(true)
                                setAllowedOverRoaming(true)
                            }
                            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
                            dm?.enqueue(request)
                            Toast.makeText(context, "Downloading $fileName...", Toast.LENGTH_SHORT).show()
                        } catch (t: Throwable) {
                            Log.w(TAG, "DownloadManager enqueue failed", t)
                        }
                    }

                    CoroutineScope(Dispatchers.IO).launch {
                        runCatching {
                            RadionDatabase.getInstance(context).downloadDao().insert(
                                DownloadEntity(
                                    fileName = fileName,
                                    url = downloadUrl,
                                    filePath = "${Environment.DIRECTORY_DOWNLOADS}/$fileName",
                                    status = "completed"
                                )
                            )
                        }
                    }
                } catch (t: Throwable) {
                    Log.w(TAG, "onExternalResponse error", t)
                }
            }
        }

        session.permissionDelegate = object : GeckoSession.PermissionDelegate {
            override fun onContentPermissionRequest(
                s: GeckoSession,
                perm: GeckoSession.PermissionDelegate.ContentPermission
            ): GeckoResult<Int> {
                val value = when (perm.permission) {
                    GeckoSession.PermissionDelegate.PERMISSION_AUTOPLAY_INAUDIBLE,
                    GeckoSession.PermissionDelegate.PERMISSION_AUTOPLAY_AUDIBLE,
                    GeckoSession.PermissionDelegate.PERMISSION_MEDIA_KEY_SYSTEM_ACCESS,
                    GeckoSession.PermissionDelegate.PERMISSION_PERSISTENT_STORAGE ->
                        GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW
                    else -> GeckoSession.PermissionDelegate.ContentPermission.VALUE_DENY
                }
                return GeckoResult.fromValue(value)
            }
        }
    }

    fun selectTab(tabId: String) {
        val target = tabs.firstOrNull { it.id == tabId }
        if (target != null) {
            activeTab.value = target
        }
    }

    fun closeTab(tabId: String) {
        val index = tabs.indexOfFirst { it.id == tabId }
        if (index != -1) {
            val removed = tabs.removeAt(index)
            try {
                if (removed.session.isOpen) {
                    removed.session.close()
                }
            } catch (ignored: Throwable) {}

            if (activeTab.value?.id == tabId) {
                activeTab.value = if (tabs.isNotEmpty()) {
                    val nextIndex = index.coerceAtMost(tabs.size - 1)
                    tabs[nextIndex]
                } else {
                    null
                }
            }
        }
    }

    fun toggleDesktopMode(tab: RadionTab) {
        val nextDesktop = !tab.isDesktop
        tab.isDesktop = nextDesktop
        tab.session.settings.userAgentOverride = settingsManager.effectiveUserAgent(nextDesktop)
        tab.session.settings.userAgentMode = if (nextDesktop) {
            GeckoSessionSettings.USER_AGENT_MODE_DESKTOP
        } else {
            GeckoSessionSettings.USER_AGENT_MODE_MOBILE
        }
        tab.session.settings.viewportMode = if (nextDesktop) {
            GeckoSessionSettings.VIEWPORT_MODE_DESKTOP
        } else {
            GeckoSessionSettings.VIEWPORT_MODE_MOBILE
        }
        tab.session.reload()
    }
}
