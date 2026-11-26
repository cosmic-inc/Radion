package org.helium.tv.browser.ui.components

import android.util.Log
import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import org.helium.tv.browser.engine.RadionTab
import org.mozilla.geckoview.GeckoView

private const val TAG = "GeckoViewContainer"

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
                try {
                    if (session != tab.session) {
                        releaseSession()
                        setSession(tab.session)
                    }
                } catch (t: Throwable) {
                    Log.e(TAG, "Error attaching session in factory", t)
                }
                onGeckoViewCreated(this)
            }
        },
        update = { geckoView ->
            try {
                // Only change if session changed; avoids repeated setSession calls during progress recompositions
                if (geckoView.session != tab.session) {
                    geckoView.releaseSession()
                    geckoView.setSession(tab.session)
                }
            } catch (t: Throwable) {
                Log.e(TAG, "Error updating session", t)
            }
        }
    )
}
