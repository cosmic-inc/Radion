package org.helium.tv.browser.ui.components

import android.os.SystemClock
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import org.helium.tv.browser.ui.theme.RadionColors
import org.mozilla.geckoview.GeckoView

class VirtualMouseController {
    var isEnabled by mutableStateOf(false)
    var cursorX by mutableFloatStateOf(960f)
    var cursorY by mutableFloatStateOf(540f)
    var isPressed by mutableStateOf(false)

    var targetGeckoView: GeckoView? = null

    private val baseStep = 24f

    fun toggle(): Boolean {
        isEnabled = !isEnabled
        return isEnabled
    }

    fun handleKeyDown(keyCode: Int): Boolean {
        if (!isEnabled) return false

        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP -> {
                cursorY = (cursorY - baseStep).coerceAtLeast(10f)
                checkAutoScroll()
                return true
            }
            KeyEvent.KEYCODE_DPAD_DOWN -> {
                cursorY = (cursorY + baseStep).coerceAtMost(2160f)
                checkAutoScroll()
                return true
            }
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                cursorX = (cursorX - baseStep).coerceAtLeast(10f)
                return true
            }
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                cursorX = (cursorX + baseStep).coerceAtMost(3840f)
                return true
            }
            KeyEvent.KEYCODE_DPAD_CENTER,
            KeyEvent.KEYCODE_ENTER -> {
                if (!isPressed) {
                    isPressed = true
                    dispatchClick(MotionEvent.ACTION_DOWN)
                }
                return true
            }
        }
        return false
    }

    fun handleKeyUp(keyCode: Int): Boolean {
        if (!isEnabled) return false

        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_CENTER,
            KeyEvent.KEYCODE_ENTER -> {
                if (isPressed) {
                    isPressed = false
                    dispatchClick(MotionEvent.ACTION_UP)
                }
                return true
            }
        }
        return false
    }

    private fun checkAutoScroll() {
        val target = targetGeckoView ?: return
        val h = target.height.toFloat().takeIf { it > 0 } ?: 1080f
        if (cursorY < 120f) {
            // Near top edge: scroll up
            dispatchScroll(-200f)
        } else if (cursorY > h - 120f) {
            // Near bottom edge: scroll down
            dispatchScroll(200f)
        }
    }

    private fun dispatchScroll(deltaY: Float) {
        val target = targetGeckoView ?: return
        val now = SystemClock.uptimeMillis()
        val event = MotionEvent.obtain(
            now, now, MotionEvent.ACTION_SCROLL,
            cursorX, cursorY, 0
        )
        target.dispatchGenericMotionEvent(event)
        event.recycle()
    }

    private fun dispatchClick(action: Int) {
        val target = targetGeckoView ?: return
        val now = SystemClock.uptimeMillis()
        val event = MotionEvent.obtain(
            now, now, action,
            cursorX, cursorY, 0
        )
        target.dispatchTouchEvent(event)
        event.recycle()
    }
}

@Composable
fun VirtualMouseOverlay(
    controller: VirtualMouseController,
    modifier: Modifier = Modifier
) {
    if (!controller.isEnabled) return

    val animatedRadius by animateFloatAsState(
        targetValue = if (controller.isPressed) 14f else 18f,
        label = "cursorRadius"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(controller.cursorX, controller.cursorY)

        // Pressed click ripple
        if (controller.isPressed) {
            drawCircle(
                color = Color(0x6600E5FF),
                radius = 28f,
                center = center
            )
        }

        // Inner translucent core
        drawCircle(
            color = Color(0x3300E5FF),
            radius = animatedRadius,
            center = center
        )

        // Outer Neon Ring
        drawCircle(
            color = RadionColors.AccentCyan,
            radius = animatedRadius,
            center = center,
            style = Stroke(width = 3.5f)
        )

        // Precision Center White Dot
        drawCircle(
            color = Color.White,
            radius = 3.5f,
            center = center
        )
    }
}
