package org.helium.tv.browser.ui.components

import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import org.helium.tv.browser.engine.RadionTab
import org.mozilla.geckoview.GeckoView

@Composable
fun GeckoViewContainer(
    tab: RadionTab,
    modifier: Modifier = Modifier,
    onGeckoViewCreated: (GeckoView) -> Unit = {}
) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            GeckoView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setSession(tab.session)
                onGeckoViewCreated(this)
            }
        },
        update = { geckoView ->
            // Keep active session attached if tab changes
            try {
                geckoView.setSession(tab.session)
            } catch (ignored: Throwable) {}
        }
    )
}
