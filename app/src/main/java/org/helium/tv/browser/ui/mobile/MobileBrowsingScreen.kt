package org.helium.tv.browser.ui.mobile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.helium.tv.browser.engine.GeckoEngineManager
import org.helium.tv.browser.engine.RadionTab
import org.helium.tv.browser.ui.components.GeckoViewContainer
import org.helium.tv.browser.ui.components.GlowingProgressBar
import org.helium.tv.browser.ui.theme.LiquidGlassSurface
import org.helium.tv.browser.ui.theme.RadionColors

@Composable
fun MobileBrowsingScreen(
    tab: RadionTab,
    engine: GeckoEngineManager,
    onHome: () -> Unit,
    onOpenTabs: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Native GeckoView Browser Frame
        GeckoViewContainer(
            tab = tab,
            modifier = Modifier.fillMaxSize()
        )

        // Glowing Loading Progress Bar at top
        GlowingProgressBar(
            progress = tab.progress,
            isLoading = tab.isLoading,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Floating Liquid Glass Bottom Pill Bar (Elevated like Gemini)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            LiquidGlassSurface(
                shape = RoundedCornerShape(32.dp),
                surfaceColor = Color(0xD90D1322),
                borderColor = RadionColors.GlassBorder,
                elevation = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Back
                    IconButton(
                        onClick = { if (tab.canGoBack) tab.session.goBack() else onHome() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = if (tab.canGoBack) RadionColors.TextPrimary else RadionColors.TextTertiary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Forward
                    IconButton(
                        onClick = { if (tab.canGoForward) tab.session.goForward() },
                        enabled = tab.canGoForward,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Forward",
                            tint = if (tab.canGoForward) RadionColors.TextPrimary else RadionColors.TextTertiary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Center Address Pill
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(20.dp),
                        surfaceColor = Color(0x33FFFFFF),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp)
                            .clickable { onHome() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "HTTPS Secure",
                                tint = RadionColors.AccentGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tab.url.removePrefix("https://").removePrefix("http://").ifBlank { "radion://home" },
                                color = RadionColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { tab.session.reload() },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Reload",
                                    tint = RadionColors.TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    // Tabs Switcher Badge Button
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(14.dp),
                        surfaceColor = RadionColors.GlassSurfaceHover,
                        modifier = Modifier
                            .size(34.dp)
                            .clickable { onOpenTabs() }
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${engine.tabs.size}",
                                color = RadionColors.AccentCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Menu / Settings
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu",
                            tint = RadionColors.TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
