package org.helium.tv.browser.ui.mobile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.helium.tv.browser.data.RadionDatabase
import org.helium.tv.browser.data.SpeedDialEntity
import org.helium.tv.browser.search.SearchSuggestionService
import org.helium.tv.browser.ui.components.SearchSuggestionsDropdown
import org.helium.tv.browser.ui.theme.LiquidGlassSurface
import org.helium.tv.browser.ui.theme.RadionColors
import org.helium.tv.browser.ui.tv.getIconForType

@Composable
fun MobileHomeScreen(
    onNavigateUrl: (String) -> Unit,
    onVoiceSearchRequest: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val db = remember { RadionDatabase.getInstance(context) }
    val speedDials by db.speedDialDao().getAllSpeedDials().collectAsState(initial = emptyList())

    var searchQuery by remember { mutableStateOf("") }
    var suggestions by remember { mutableStateOf<List<String>>(emptyList()) }

    LaunchedEffect(searchQuery) {
        if (searchQuery.trim().length >= 2) {
            suggestions = SearchSuggestionService.getSuggestions(searchQuery)
        } else {
            suggestions = emptyList()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RadionColors.BackgroundGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            // TOP AREA: Minimal & clean (+ quick action box, zero clutter)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RADION",
                    color = RadionColors.TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable { onNavigateUrl("https://www.google.com") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "New Search",
                                tint = RadionColors.AccentCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = RadionColors.TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Floating Liquid Glass Search Bar
            LiquidGlassSurface(
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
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
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = RadionColors.TextPrimary,
                            fontSize = 15.sp
                        ),
                        cursorBrush = SolidColor(RadionColors.AccentCyan),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                if (searchQuery.isNotBlank()) {
                                    onNavigateUrl(SearchSuggestionService.resolveUrl(searchQuery))
                                }
                            }
                        ),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search or enter URL...",
                                    color = RadionColors.TextSecondary,
                                    fontSize = 15.sp
                                )
                            }
                            inner()
                        }
                    )

                    IconButton(onClick = onVoiceSearchRequest) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Voice Search",
                            tint = RadionColors.AccentCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Live Suggestions
            if (suggestions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                SearchSuggestionsDropdown(
                    suggestions = suggestions,
                    onSelectSuggestion = { chosen ->
                        onNavigateUrl(SearchSuggestionService.resolveUrl(chosen))
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Speed Dial Grid
            Text(
                text = "Favorites",
                color = RadionColors.TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(speedDials, key = { it.id }) { item ->
                    MobileSpeedDialCard(
                        item = item,
                        onClick = { onNavigateUrl(item.url) }
                    )
                }
            }
        }
    }
}

@Composable
fun MobileSpeedDialCard(
    item: SpeedDialEntity,
    onClick: () -> Unit
) {
    LiquidGlassSurface(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .height(85.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = getIconForType(item.iconType),
                contentDescription = item.title,
                tint = RadionColors.AccentCyan,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.title,
                color = RadionColors.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}
