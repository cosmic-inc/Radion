package org.helium.tv.browser.engine

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.helium.tv.browser.core.RadionRustCore
import org.helium.tv.browser.data.HistoryEntity
import org.helium.tv.browser.data.RadionDatabase
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.WebRequestError
import java.util.UUID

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
    private var _runtime: GeckoRuntime? = null

    val runtime: GeckoRuntime
        get() {
            return _runtime ?: synchronized(this) {
                _runtime ?: try {
                    val settings = GeckoRuntimeSettings.Builder()
                        .aboutConfigEnabled(false)
                        .javaScriptEnabled(true)
                        .build()
                    GeckoRuntime.create(context, settings).also { rt ->
                        _runtime = rt
                        // Initialize Rust core early
                        RadionRustCore.engineInfo()
                        // Safely register built-in WebExtension asynchronously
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

    // Fullscreen video listener for HTML5 video playback
    var onFullScreenChange: ((Boolean) -> Unit)? = null

    fun warmUp() {
        val rt = runtime
        Log.i(TAG, "GeckoRuntime initialized successfully: $rt")
    }

    fun createTab(
        url: String = "",
        isIncognito: Boolean = false,
        isDesktop: Boolean = false
    ): RadionTab {
        val tabId = UUID.randomUUID().toString()
        val sessionSettings = GeckoSessionSettings.Builder()
            .usePrivateMode(isIncognito)
            .useTrackingProtection(true)
            .allowJavascript(true)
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

        // Open session with runtime
        if (!session.isOpen) {
            session.open(runtime)
        }

        if (url.isNotBlank()) {
            session.loadUri(url)
        }

        tabs.add(tab)
        activeTab.value = tab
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
                if (request.isRedirect || request.target == GeckoSession.NavigationDelegate.TARGET_WINDOW_CURRENT) {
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
