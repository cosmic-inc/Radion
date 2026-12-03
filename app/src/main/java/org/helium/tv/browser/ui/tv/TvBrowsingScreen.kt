package org.helium.tv.browser.ui.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.helium.tv.browser.data.SettingsManager
import org.helium.tv.browser.engine.GeckoEngineManager
import org.helium.tv.browser.engine.RadionTab
import org.helium.tv.browser.ui.components.GeckoViewContainer
import org.helium.tv.browser.ui.components.GlowingProgressBar
import org.helium.tv.browser.ui.components.SmartBackActionBar
import org.helium.tv.browser.ui.components.VirtualMouseController
import org.helium.tv.browser.ui.components.VirtualMouseOverlay
import org.helium.tv.browser.ui.theme.LiquidGlassSurface
import org.helium.tv.browser.ui.theme.RadionColors
import org.mozilla.geckoview.GeckoView

@Composable
fun TvBrowsingScreen(
    tab: RadionTab,
    engine: GeckoEngineManager,
    virtualMouse: VirtualMouseController,
    showSmartBackBar: Boolean,
    onDismissSmartBackBar: () -> Unit,
    onHome: () -> Unit,
    onOpenTabs: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings = remember { SettingsManager.getInstance(context) }
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val horizontalFramePad = ((screenWidth * settings.tvFrameMarginPercent) / 100f).dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RadionColors.BackgroundGradient)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = if (settings.tvFrameMarginPercent == 0) 0.dp else horizontalFramePad,
                    vertical = if (settings.tvFrameMarginPercent == 0) 0.dp else 12.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // LEFT MARGIN: Floating Vertical Liquid Glass Pill (ONLY: Home, Tabs, Bookmarks)
            LiquidGlassSurface(
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier
                    .padding(end = 12.dp)
                    .fillMaxHeight(0.6f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TvPillIconButton(
                        icon = Icons.Default.Home,
                        label = "Home",
                        tint = RadionColors.AccentCyan,
                        onClick = onHome
                    )
                    TvPillIconButton(
                        icon = Icons.Default.Layers,
                        label = "Tabs",
                        tint = RadionColors.TextPrimary,
                        onClick = onOpenTabs
                    )
                    TvPillIconButton(
                        icon = Icons.Default.Bookmark,
                        label = "Bookmarks",
                        tint = RadionColors.AccentAmber,
                        onClick = onOpenBookmarks
                    )
                }
            }

            // CENTER: Centered Web Frame (With Side Margins & Rounded Corners)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .shadow(elevation = 16.dp, shape = RoundedCornerShape(20.dp), spotColor = Color.Black)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black)
                    .border(width = 1.dp, color = RadionColors.GlassBorder, shape = RoundedCornerShape(20.dp))
            ) {
                // GeckoView Native Engine Container
                GeckoViewContainer(
                    tab = tab,
                    onGeckoViewCreated = { gv: GeckoView ->
                        virtualMouse.targetGeckoView = gv
                    }
                )

                // Glowing Progress Bar at top of Web Frame
                GlowingProgressBar(
                    progress = tab.progress,
                    isLoading = tab.isLoading,
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                // Virtual Mouse Overlay
                VirtualMouseOverlay(
                    controller = virtualMouse,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // RIGHT MARGIN: Floating Vertical Liquid Glass Pill (ONLY: Downloads, History, Incognito, Settings)
            LiquidGlassSurface(
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier
                    .padding(start = 12.dp)
                    .fillMaxHeight(0.7f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TvPillIconButton(
                        icon = Icons.Default.Download,
                        label = "Downloads",
                        tint = RadionColors.AccentGreen,
                        onClick = onOpenDownloads
                    )
                    TvPillIconButton(
                        icon = Icons.Default.History,
                        label = "History",
                        tint = RadionColors.AccentPurple,
                        onClick = onOpenHistory
                    )
                    TvPillIconButton(
                        icon = if (tab.isIncognito) Icons.Default.VisibilityOff else Icons.Default.Security,
                        label = "Incognito",
                        tint = if (tab.isIncognito) RadionColors.AccentCoral else RadionColors.TextSecondary,
                        onClick = {
                            // Toggle new incognito tab
                            engine.createTab(url = "https://duckduckgo.com", isIncognito = true)
                        }
                    )
                    TvPillIconButton(
                        icon = Icons.Default.Settings,
                        label = "Settings",
                        tint = RadionColors.TextPrimary,
                        onClick = onOpenSettings
                    )
                }
            }
        }

        // Smart Back Button (Bottom Action Bar with 5 quick buttons)
        SmartBackActionBar(
            visible = showSmartBackBar,
            tab = tab,
            onDismiss = onDismissSmartBackBar,
            onHome = onHome,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun TvPillIconButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    LiquidGlassSurface(
        shape = RoundedCornerShape(16.dp),
        isFocused = isFocused,
        focusedScale = 1.15f,
        focusedBorderColor = RadionColors.AccentCyan,
        modifier = Modifier
            .size(44.dp)
            .focusable(interactionSource = interactionSource)
            .clickable(interactionSource = interactionSource, indication = null) {
                onClick()
            }
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isFocused) RadionColors.AccentCyan else tint,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
