package org.helium.tv.browser.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.mozilla.geckoview.GeckoSession

class RadionTab(
    val id: String,
    val session: GeckoSession,
    initialTitle: String = "New Tab",
    initialUrl: String = "",
    val isIncognito: Boolean = false,
    initialDesktop: Boolean = false
) {
    var title by mutableStateOf(initialTitle)
    var url by mutableStateOf(initialUrl)
    var isDesktop by mutableStateOf(initialDesktop)
    var progress by mutableIntStateOf(0)
    var isLoading by mutableStateOf(false)
    var canGoBack by mutableStateOf(false)
    var canGoForward by mutableStateOf(false)
}
