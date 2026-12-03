package org.helium.tv.browser.ui.mobile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.helium.tv.browser.data.SettingsManager
import org.helium.tv.browser.engine.GeckoEngineManager
import org.helium.tv.browser.engine.RadionTab
import org.helium.tv.browser.search.SearchSuggestionService
import org.helium.tv.browser.ui.components.GeckoViewContainer
import org.helium.tv.browser.ui.components.GlowingProgressBar
import org.helium.tv.browser.ui.components.SearchSuggestionsDropdown
import org.helium.tv.browser.ui.theme.LiquidGlassPill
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
    val context = LocalContext.current
    val settings = remember { SettingsManager.getInstance(context) }
    var showOmniboxOverlay by remember { mutableStateOf(false) }
    var omniboxText by remember(tab.url) { mutableStateOf(tab.url) }
    var suggestions by remember { mutableStateOf<List<String>>(emptyList()) }

    LaunchedEffect(omniboxText, showOmniboxOverlay) {
        if (showOmniboxOverlay && omniboxText.trim().length >= 2) {
            suggestions = SearchSuggestionService.getSuggestions(omniboxText)
        } else {
            suggestions = emptyList()
        }
    }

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
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
        )

        // Floating Liquid Glass Bottom Dock
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            LiquidGlassSurface(
                shape = RoundedCornerShape(32.dp),
                surfaceColor = RadionColors.GlassDarkSurface,
                borderBrush = RadionColors.GlassBorderBrush,
                elevation = 16.dp,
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
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = if (tab.canGoBack) RadionColors.TextPrimary else RadionColors.TextTertiary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    // Forward
                    IconButton(
                        onClick = { if (tab.canGoForward) tab.session.goForward() },
                        enabled = tab.canGoForward,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Forward",
                            tint = if (tab.canGoForward) RadionColors.TextPrimary else RadionColors.TextTertiary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    // Center Frosted Address Pill (Tap to edit URL / Search)
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(22.dp),
                        surfaceColor = Color(0x26FFFFFF),
                        borderBrush = RadionColors.GlassBorderBrush,
                        elevation = 2.dp,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                            .clickable {
                                omniboxText = tab.url
                                showOmniboxOverlay = true
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "HTTPS Secure",
                                tint = if (tab.url.startsWith("https://")) RadionColors.AccentGreen else RadionColors.AccentAmber,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tab.url
                                    .removePrefix("https://")
                                    .removePrefix("http://")
                                    .removePrefix("www.")
                                    .ifBlank { "radion://home" },
                                color = RadionColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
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
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    // Home Button
                    IconButton(
                        onClick = onHome,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Home",
                            tint = RadionColors.TextPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    // Tabs Switcher Badge Button
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(12.dp),
                        surfaceColor = RadionColors.GlassSurfaceHover,
                        modifier = Modifier
                            .size(32.dp)
                            .clickable { onOpenTabs() }
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${engine.tabs.size}",
                                color = RadionColors.AccentCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Menu / Settings
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu",
                            tint = RadionColors.TextPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // Frosted Glass Inline Omnibox Overlay
        AnimatedVisibility(
            visible = showOmniboxOverlay,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xCC030712))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showOmniboxOverlay = false }
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    LiquidGlassPill(
                        isFocused = true,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = RadionColors.AccentCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            BasicTextField(
                                value = omniboxText,
                                onValueChange = { omniboxText = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = RadionColors.TextPrimary,
                                    fontSize = 15.sp
                                ),
                                cursorBrush = SolidColor(RadionColors.AccentCyan),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                                keyboardActions = KeyboardActions(
                                    onGo = {
                                        if (omniboxText.isNotBlank()) {
                                            val resolved = SearchSuggestionService.resolveUrl(omniboxText, settings)
                                            tab.url = resolved
                                            tab.session.loadUri(resolved)
                                            showOmniboxOverlay = false
                                        }
                                    }
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            if (omniboxText.isNotEmpty()) {
                                IconButton(
                                    onClick = { omniboxText = "" },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = RadionColors.TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (suggestions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        SearchSuggestionsDropdown(
                            suggestions = suggestions,
                            onSelectSuggestion = { chosen ->
                                val resolved = SearchSuggestionService.resolveUrl(chosen, settings)
                                tab.url = resolved
                                tab.session.loadUri(resolved)
                                showOmniboxOverlay = false
                            }
                        )
                    }
                }
            }
        }
    }
}
