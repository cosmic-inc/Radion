package org.helium.tv.browser.ui.mobile

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VisibilityOff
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
import org.helium.tv.browser.ui.theme.bouncyClickable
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
            .background(RadionColors.SlateBackground)
    ) {
        // Native GeckoView Browser Frame (Edge-to-Edge)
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

        // Repositionable Floating CircleShape Liquid Glass Toolbar (TOP / BOTTOM / FLOATING)
        val barAlignment = when (settings.addressBarPosition) {
            AddressBarPosition.TOP -> Alignment.TopCenter
            AddressBarPosition.BOTTOM -> Alignment.BottomCenter
            AddressBarPosition.FLOATING -> Alignment.BottomCenter
        }

        val barContainerModifier = Modifier
            .align(barAlignment)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .let { mod ->
                when (settings.addressBarPosition) {
                    AddressBarPosition.TOP -> mod.statusBarsPadding().padding(horizontal = 14.dp, vertical = 12.dp)
                    AddressBarPosition.BOTTOM -> mod.navigationBarsPadding().padding(horizontal = 14.dp, vertical = 12.dp)
                    AddressBarPosition.FLOATING -> mod
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 20.dp)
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
            LiquidGlassPill(
                isFocused = settings.addressBarPosition == AddressBarPosition.FLOATING,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (settings.addressBarPosition == AddressBarPosition.FLOATING) {
                        Icon(
                            imageVector = Icons.Rounded.DragIndicator,
                            contentDescription = "Drag Address Bar",
                            tint = RadionColors.AccentCyan,
                            modifier = Modifier
                                .padding(start = 4.dp)
                                .size(18.dp)
                        )
                    }

                    // Back
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .bouncyClickable { if (tab.canGoBack) tab.session.goBack() else onHome() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = if (tab.canGoBack) RadionColors.TextPrimary else RadionColors.TextTertiary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    // Forward
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .bouncyClickable { if (tab.canGoForward) tab.session.goForward() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Forward",
                            tint = if (tab.canGoForward) RadionColors.TextPrimary else RadionColors.TextTertiary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    // Center Frosted Address Pill (CircleShape, 1.dp translucent border)
                    LiquidGlassPill(
                        onClick = {
                            omniboxText = tab.url
                            showOmniboxOverlay = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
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
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .bouncyClickable { tab.session.reload() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Reload",
                                    tint = RadionColors.TextSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    // Home Button
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .bouncyClickable { onHome() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = "Home",
                            tint = RadionColors.TextPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    // Tabs Switcher Badge Pill
                    LiquidGlassPill(
                        onClick = onOpenTabs,
                        modifier = Modifier.size(32.dp)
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
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .bouncyClickable { showQuickMenu = !showQuickMenu },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Menu",
                            tint = if (showQuickMenu) RadionColors.AccentCyan else RadionColors.TextPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // Quick-Access Frosted Glass Command Sheet with Spring Bounce
        AnimatedVisibility(
            visible = showQuickMenu,
            enter = fadeIn() + scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            ),
            exit = fadeOut() + scaleOut(targetScale = 0.92f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(RadionColors.SlateBackground.copy(alpha = 0.65f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showQuickMenu = false }
                    .navigationBarsPadding()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 78.dp),
                contentAlignment = if (settings.addressBarPosition == AddressBarPosition.TOP) {
                    Alignment.TopEnd
                } else {
                    Alignment.BottomEnd
                }
            ) {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(28.dp),
                    surfaceColor = RadionColors.ElevatedPill,
                    borderBrush = RadionColors.GlassBorderBrush,
                    elevation = 20.dp,
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {}
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Quick Toggles Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickPillChip(
                                icon = Icons.Rounded.BookmarkAdd,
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
                                icon = Icons.Rounded.DesktopWindows,
                                label = "Desktop",
                                active = tab.isDesktop,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    engine.toggleDesktopMode(tab)
                                    showQuickMenu = false
                                }
                            )
                            QuickPillChip(
                                icon = Icons.Rounded.Shield,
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

                        Spacer(modifier = Modifier.height(12.dp))

                        QuickMenuRow(
                            icon = Icons.Rounded.OpenWith,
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
                            icon = Icons.Rounded.VisibilityOff,
                            label = "New Incognito Tab",
                            onClick = {
                                engine.createTab(url = "https://www.google.com", isIncognito = true)
                                showQuickMenu = false
                            }
                        )
                        QuickMenuRow(
                            icon = Icons.Rounded.Bookmark,
                            label = "Bookmarks",
                            onClick = {
                                showQuickMenu = false
                                onOpenBookmarks()
                            }
                        )
                        QuickMenuRow(
                            icon = Icons.Rounded.History,
                            label = "History",
                            onClick = {
                                showQuickMenu = false
                                onOpenHistory()
                            }
                        )
                        QuickMenuRow(
                            icon = Icons.Rounded.Download,
                            label = "Downloads",
                            onClick = {
                                showQuickMenu = false
                                onOpenDownloads()
                            }
                        )
                        QuickMenuRow(
                            icon = Icons.Rounded.Settings,
                            label = "Settings (1.6 Horizon)",
                            onClick = {
                                showQuickMenu = false
                                onOpenSettings()
                            }
                        )
                    }
                }
            }
        }

        // Frosted Glass Inline Omnibox Overlay with Fluid Expansion
        AnimatedVisibility(
            visible = showOmniboxOverlay,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(RadionColors.SlateBackground.copy(alpha = 0.80f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showOmniboxOverlay = false }
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                ) {
                    LiquidGlassPill(
                        isFocused = true,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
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
                                        imageVector = Icons.Rounded.Close,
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
            .clip(RoundedCornerShape(18.dp))
            .background(if (active) RadionColors.AccentCyan.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f))
            .border(
                1.dp,
                if (active) RadionColors.AccentCyan else Color.White.copy(alpha = 0.12f),
                RoundedCornerShape(18.dp)
            )
            .bouncyClickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) RadionColors.AccentCyan else RadionColors.TextPrimary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.size(4.dp))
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
            .clip(CircleShape)
            .bouncyClickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 11.dp),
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
