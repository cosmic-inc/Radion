package org.helium.tv.browser.engine

import android.content.Context
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.helium.tv.browser.data.HistoryEntity
import org.helium.tv.browser.data.RadionDatabase
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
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

    val runtime: GeckoRuntime by lazy {
        val settings = GeckoRuntimeSettings.Builder()
            .aboutConfigEnabled(false)
            .javaScriptEnabled(true)
            .build()
        GeckoRuntime.create(context, settings).also { rt ->
            // Register built-in Radion Core WebExtension
            try {
                rt.webExtensionController
                    .ensureBuiltIn(
                        "resource://android/assets/extensions/radion_core/",
                        "radion-core@cosmic-inc.org"
                    )
                    .accept(
                        { ext -> Log.i(TAG, "Radion WebExtension installed: ${ext?.id}") },
                        { err -> Log.w(TAG, "Radion WebExtension error", err) }
                    )
            } catch (t: Throwable) {
                Log.w(TAG, "Non-fatal error loading WebExtension", t)
            }
        }
    }

    val tabs = mutableStateListOf<RadionTab>()
    val activeTab = mutableStateOf<RadionTab?>(null)

    // Fullscreen video listener for HTML5 video playback
    var onFullScreenChange: ((Boolean) -> Unit)? = null

    fun warmUp() {
        // Pre-warm the Gecko runtime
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

        // Attach delegates
        session.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(s: GeckoSession, newUrl: String) {
                tab.isLoading = true
                tab.progress = 10
            }

            override fun onPageStop(s: GeckoSession, success: Boolean) {
                tab.isLoading = false
                tab.progress = 100
            }

            override fun onProgressChange(s: GeckoSession, progress: Int) {
                tab.progress = progress
                tab.isLoading = progress in 1..99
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
                    tab.url = newUrl
                    if (!isIncognito) {
                        // Record in Room History
                        CoroutineScope(Dispatchers.IO).launch {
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

            override fun onCanGoBack(s: GeckoSession, canGoBack: Boolean) {
                tab.canGoBack = canGoBack
            }

            override fun onCanGoForward(s: GeckoSession, canGoForward: Boolean) {
                tab.canGoForward = canGoForward
            }
        }

        session.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onTitleChange(s: GeckoSession, title: String?) {
                if (!title.isNullOrBlank()) {
                    tab.title = title
                }
            }

            override fun onFullScreen(s: GeckoSession, fullScreen: Boolean) {
                onFullScreenChange?.invoke(fullScreen)
            }
        }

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
        val newSettings = tab.session.settings.buildUpon()
            .userAgentMode(
                if (nextDesktop) GeckoSessionSettings.USER_AGENT_MODE_DESKTOP
                else GeckoSessionSettings.USER_AGENT_MODE_MOBILE
            )
            .viewportMode(
                if (nextDesktop) GeckoSessionSettings.VIEWPORT_MODE_DESKTOP
                else GeckoSessionSettings.VIEWPORT_MODE_MOBILE
            )
            .build()
        tab.session.settings.set(newSettings)
        tab.session.reload()
    }
}
