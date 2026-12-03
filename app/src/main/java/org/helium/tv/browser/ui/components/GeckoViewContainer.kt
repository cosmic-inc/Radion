package org.helium.tv.browser.ui.components

import android.annotation.SuppressLint
import android.util.Log
import android.view.MotionEvent
import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import org.helium.tv.browser.engine.RadionTab
import org.mozilla.geckoview.GeckoView

private const val TAG = "GeckoViewContainer"

@SuppressLint("ClickableViewAccessibility")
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
                // Ensure GeckoView receives 100% of horizontal & vertical touch gestures
                // (fixes horizontal swipe on Google Search tabs, carousels, etc.)
                setOnTouchListener { view, event ->
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                            view.parent?.requestDisallowInterceptTouchEvent(true)
                        }
                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                            view.parent?.requestDisallowInterceptTouchEvent(false)
                        }
                    }
                    false
                }
                try {
                    setSession(tab.session)
                } catch (t: Throwable) {
                    Log.e(TAG, "Error attaching session in factory", t)
                }
                onGeckoViewCreated(this)
            }
        },
        update = { geckoView ->
            try {
                if (geckoView.session != tab.session) {
                    geckoView.releaseSession()
                    geckoView.setSession(tab.session)
                }
            } catch (t: Throwable) {
                Log.e(TAG, "Error updating session", t)
            }
        },
        onRelease = { geckoView ->
            try {
                geckoView.releaseSession()
            } catch (t: Throwable) {
                Log.w(TAG, "Error releasing session", t)
            }
        }
    )
}
