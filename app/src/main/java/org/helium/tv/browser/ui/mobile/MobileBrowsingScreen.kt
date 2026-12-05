package org.helium.tv.browser.ui.mobile

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.helium.tv.browser.data.AddressBarPosition
import org.helium.tv.browser.data.BookmarkEntity
import org.helium.tv.browser.data.RadionDatabase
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
import kotlin.math.roundToInt

@Composable
fun MobileBrowsingScreen(
    tab: RadionTab,
    engine: GeckoEngineManager,
    onHome: () -> Unit,
    onOpenTabs: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenBookmarks: () -> Unit = {},
    onOpenHistory: () -> Unit = {},
    onOpenDownloads: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings = remember { SettingsManager.getInstance(context) }
    val db = remember { RadionDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()

    var showOmniboxOverlay by remember { mutableStateOf(false) }
    var showQuickMenu by remember { mutableStateOf(false) }
    var omniboxText by remember(tab.url) { mutableStateOf(tab.url) }
    var suggestions by remember { mutableStateOf<List<String>>(emptyList()) }

    var dragOffsetX by remember { mutableFloatStateOf(settings.addressBarOffsetX) }
    var dragOffsetY by remember { mutableFloatStateOf(settings.addressBarOffsetY) }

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

        // Repositionable Floating Liquid Glass Address Bar (TOP / BOTTOM / FLOATING)
        val barAlignment = when (settings.addressBarPosition) {
            AddressBarPosition.TOP -> Alignment.TopCenter
            AddressBarPosition.BOTTOM -> Alignment.BottomCenter
            AddressBarPosition.FLOATING -> Alignment.BottomCenter
        }

        val barContainerModifier = Modifier
            .align(barAlignment)
            .let { mod ->
                when (settings.addressBarPosition) {
                    AddressBarPosition.TOP -> mod.statusBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp)
                    AddressBarPosition.BOTTOM -> mod.navigationBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp)
                    AddressBarPosition.FLOATING -> mod
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 18.dp)
                        .offset { IntOffset(dragOffsetX.roundToInt(), dragOffsetY.roundToInt()) }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragEnd = {
                                    settings.updateAddressBarOffset(dragOffsetX, dragOffsetY)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragOffsetX = (dragOffsetX + dragAmount.x).coerceIn(-180f, 180f)
                                    dragOffsetY = (dragOffsetY + dragAmount.y).coerceIn(-1400f, 80f)
                                }
                            )
                        }
                }
            }

        Box(modifier = barContainerModifier) {
            LiquidGlassSurface(
                shape = RoundedCornerShape(32.dp),
                surfaceColor = RadionColors.GlassDarkSurface,
                borderBrush = if (settings.addressBarPosition == AddressBarPosition.FLOATING) {
                    RadionColors.GlassBorderFocusedBrush
                } else {
                    RadionColors.GlassBorderBrush
                },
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
                    if (settings.addressBarPosition == AddressBarPosition.FLOATING) {
                        Icon(
                            imageVector = Icons.Default.DragIndicator,
                            contentDescription = "Drag Address Bar",
                            tint = RadionColors.AccentCyan,
                            modifier = Modifier
                                .padding(start = 4.dp)
                                .size(18.dp)
                        )
                    }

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

                    // Quick Command Menu
                    IconButton(
                        onClick = { showQuickMenu = !showQuickMenu },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu",
                            tint = if (showQuickMenu) RadionColors.AccentCyan else RadionColors.TextPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // Quick-Access Frosted Glass Command Sheet
        AnimatedVisibility(
            visible = showQuickMenu,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99030712))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showQuickMenu = false }
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 78.dp),
                contentAlignment = if (settings.addressBarPosition == AddressBarPosition.TOP) {
                    Alignment.TopEnd
                } else {
                    Alignment.BottomEnd
                }
            ) {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(24.dp),
                    surfaceColor = Color(0xEC070D1A),
                    borderBrush = RadionColors.GlassBorderBrush,
                    elevation = 18.dp,
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {}
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        // Quick Toggles Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickPillChip(
                                icon = Icons.Default.BookmarkAdd,
                                label = "Bookmark",
                                active = false,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    scope.launch {
                                        db.bookmarkDao().insert(
                                            BookmarkEntity(
                                                title = tab.title.ifBlank { tab.url },
                                                url = tab.url
                                            )
                                        )
                                    }
                                    Toast.makeText(context, "Bookmarked!", Toast.LENGTH_SHORT).show()
                                    showQuickMenu = false
                                }
                            )
                            QuickPillChip(
                                icon = Icons.Default.DesktopWindows,
                                label = "Desktop",
                                active = tab.isDesktop,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    engine.toggleDesktopMode(tab)
                                    showQuickMenu = false
                                }
                            )
                            QuickPillChip(
                                icon = Icons.Default.Shield,
                                label = "Ad-Shield",
                                active = settings.adBlockEnabled,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    settings.updateAdBlockEnabled(!settings.adBlockEnabled)
                                    engine.applyRuntimeSettings()
                                    Toast.makeText(
                                        context,
                                        if (settings.adBlockEnabled) "Ad-Shield ON" else "Ad-Shield OFF",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        QuickMenuRow(
                            icon = Icons.Default.OpenWith,
                            label = "Move Address Bar (${settings.addressBarPosition.label})",
                            onClick = {
                                val next = settings.cycleAddressBarPosition()
                                if (next != AddressBarPosition.FLOATING) {
                                    dragOffsetX = 0f
                                    dragOffsetY = 0f
                                    settings.updateAddressBarOffset(0f, 0f)
                                }
                                Toast.makeText(context, "Bar: ${next.label}", Toast.LENGTH_SHORT).show()
                                showQuickMenu = false
                            }
                        )
                        QuickMenuRow(
                            icon = Icons.Default.VisibilityOff,
                            label = "New Incognito Tab",
                            onClick = {
                                engine.createTab(url = "https://www.google.com", isIncognito = true)
                                showQuickMenu = false
                            }
                        )
                        QuickMenuRow(
                            icon = Icons.Default.Bookmark,
                            label = "Bookmarks",
                            onClick = {
                                showQuickMenu = false
                                onOpenBookmarks()
                            }
                        )
                        QuickMenuRow(
                            icon = Icons.Default.History,
                            label = "History",
                            onClick = {
                                showQuickMenu = false
                                onOpenHistory()
                            }
                        )
                        QuickMenuRow(
                            icon = Icons.Default.Download,
                            label = "Downloads",
                            onClick = {
                                showQuickMenu = false
                                onOpenDownloads()
                            }
                        )
                        QuickMenuRow(
                            icon = Icons.Default.Settings,
                            label = "Settings (v1.6 Horizon)",
                            onClick = {
                                showQuickMenu = false
                                onOpenSettings()
                            }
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

@Composable
private fun QuickPillChip(
    icon: ImageVector,
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) RadionColors.AccentCyan.copy(alpha = 0.22f) else Color(0x18FFFFFF))
            .border(
                1.dp,
                if (active) RadionColors.AccentCyan else RadionColors.GlassBorder,
                RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) RadionColors.AccentCyan else RadionColors.TextPrimary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (active) RadionColors.AccentCyan else RadionColors.TextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun QuickMenuRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = RadionColors.AccentCyan,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            color = RadionColors.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
