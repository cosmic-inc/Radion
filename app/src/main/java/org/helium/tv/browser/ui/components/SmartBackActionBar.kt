package org.helium.tv.browser.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.helium.tv.browser.engine.RadionTab
import org.helium.tv.browser.ui.theme.LiquidGlassSurface
import org.helium.tv.browser.ui.theme.RadionColors

@Composable
fun SmartBackActionBar(
    visible: Boolean,
    tab: RadionTab,
    onDismiss: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    var zoomLevel by remember { mutableFloatStateOf(1.0f) }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(32.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Back
                SmartActionButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    label = "Back",
                    enabled = tab.canGoBack
                ) {
                    if (tab.canGoBack) tab.session.goBack()
                    onDismiss()
                }

                // 2. Forward
                SmartActionButton(
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    label = "Forward",
                    enabled = tab.canGoForward
                ) {
                    if (tab.canGoForward) tab.session.goForward()
                    onDismiss()
                }

                // 3. Reload
                SmartActionButton(
                    icon = Icons.Default.Refresh,
                    label = "Reload"
                ) {
                    tab.session.reload()
                    onDismiss()
                }

                // 4. Zoom (+/-)
                SmartActionButton(
                    icon = if (zoomLevel >= 1.2f) Icons.Default.ZoomOut else Icons.Default.ZoomIn,
                    label = if (zoomLevel >= 1.2f) "Zoom Out" else "Zoom In"
                ) {
                    zoomLevel = if (zoomLevel >= 1.2f) 1.0f else 1.25f
                    // Update zoom via GeckoSession settings
                    val newSettings = tab.session.settings.buildUpon()
                        .displayZoomControls(false)
                        .build()
                    tab.session.settings.set(newSettings)
                    onDismiss()
                }

                // 5. Home / Exit
                SmartActionButton(
                    icon = Icons.Default.Home,
                    label = "Home / Exit"
                ) {
                    onHome()
                    onDismiss()
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Close Button
                SmartActionButton(
                    icon = Icons.Default.Close,
                    label = "Close"
                ) {
                    onDismiss()
                }
            }
        }
    }
}

@Composable
fun SmartActionButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    LiquidGlassSurface(
        shape = RoundedCornerShape(20.dp),
        isFocused = isFocused,
        focusedScale = 1.12f,
        surfaceColor = if (isFocused) RadionColors.GlassSurfaceHover else RadionColors.GlassSurface,
        modifier = Modifier
            .focusable(enabled = enabled, interactionSource = interactionSource)
            .clickable(enabled = enabled, interactionSource = interactionSource, indication = null) {
                onClick()
            }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterVertically,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (!enabled) RadionColors.TextTertiary
                else if (isFocused) RadionColors.AccentCyan
                else RadionColors.TextPrimary,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = label,
                color = if (!enabled) RadionColors.TextTertiary
                else if (isFocused) RadionColors.AccentCyan
                else RadionColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}
