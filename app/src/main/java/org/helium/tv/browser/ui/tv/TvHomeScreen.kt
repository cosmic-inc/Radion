package org.helium.tv.browser.ui.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.helium.tv.browser.data.RadionDatabase
import org.helium.tv.browser.data.SpeedDialEntity
import org.helium.tv.browser.search.SearchSuggestionService
import org.helium.tv.browser.ui.components.SearchSuggestionsDropdown
import org.helium.tv.browser.ui.theme.LiquidGlassSurface
import org.helium.tv.browser.ui.theme.RadionColors

@Composable
fun TvHomeScreen(
    onNavigateUrl: (String) -> Unit,
    onVoiceSearchRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val db = remember { RadionDatabase.getInstance(context) }
    val speedDials by db.speedDialDao().getAllSpeedDials().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var suggestions by remember { mutableStateOf<List<String>>(emptyList()) }
    var showAddSiteDialog by remember { mutableStateOf(false) }

    // Live Search Suggestions fetcher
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
                .padding(horizontal = 72.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header: Brand Title & Spatial Engine Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                Text(
                    text = "RADION",
                    color = RadionColors.TextPrimary,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp
                )
                Spacer(modifier = Modifier.width(12.dp))
                LiquidGlassSurface(
                    shape = RoundedCornerShape(12.dp),
                    surfaceColor = RadionColors.GlassSurfaceHover,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(
                        text = "GECKOVIEW WEBRENDER",
                        color = RadionColors.AccentCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Centered Liquid Glass Pill Search Bar
            val searchInteractionSource = remember { MutableInteractionSource() }
            val isSearchFocused by searchInteractionSource.collectIsFocusedAsState()

            Box(
                modifier = Modifier
                    .width(680.dp)
                    .zIndex(10f)
            ) {
                Column {
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(32.dp),
                        isFocused = isSearchFocused,
                        focusedScale = 1.02f,
                        focusedBorderColor = RadionColors.AccentCyan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusable(interactionSource = searchInteractionSource)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = if (isSearchFocused) RadionColors.AccentCyan else RadionColors.TextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = RadionColors.TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Normal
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
                                decorationBox = { innerTextField ->
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search with Google or enter URL...",
                                            color = RadionColors.TextSecondary,
                                            fontSize = 16.sp
                                        )
                                    }
                                    innerTextField()
                                }
                            )

                            // Voice Search (Mic) Button
                            IconButton(onClick = onVoiceSearchRequest) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Voice Search",
                                    tint = RadionColors.AccentCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    // Live Search Suggestions Dropdown
                    if (suggestions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        SearchSuggestionsDropdown(
                            suggestions = suggestions,
                            onSelectSuggestion = { chosen ->
                                onNavigateUrl(SearchSuggestionService.resolveUrl(chosen))
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // 4x2 Grid of Large Rounded Liquid Glass Speed Dial Cards
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier
                    .width(960.dp)
                    .weight(1f)
            ) {
                items(speedDials, key = { it.id }) { item ->
                    TvSpeedDialCard(
                        item = item,
                        onClick = { onNavigateUrl(item.url) }
                    )
                }

                // "+ Add Site" Card
                item {
                    TvAddSiteCard(onClick = { showAddSiteDialog = true })
                }
            }
        }

        // Add Custom Site Dialog
        if (showAddSiteDialog) {
            AddSiteDialog(
                onDismiss = { showAddSiteDialog = false },
                onAdd = { title, url ->
                    scope.launch {
                        db.speedDialDao().insert(
                            SpeedDialEntity(
                                title = title,
                                url = SearchSuggestionService.resolveUrl(url),
                                iconType = "custom",
                                orderIndex = speedDials.size
                            )
                        )
                        showAddSiteDialog = false
                    }
                }
            )
        }
    }
}

private fun Modifier.zIndex(zIndex: Float): Modifier = this.then(
    androidx.compose.ui.zIndex(zIndex)
)

@Composable
fun TvSpeedDialCard(
    item: SpeedDialEntity,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    LiquidGlassSurface(
        shape = RoundedCornerShape(24.dp),
        isFocused = isFocused,
        focusedScale = 1.08f,
        focusedBorderColor = RadionColors.AccentCyan,
        modifier = Modifier
            .height(115.dp)
            .focusable(interactionSource = interactionSource)
            .clickable(interactionSource = interactionSource, indication = null) {
                onClick()
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = getIconForType(item.iconType),
                    contentDescription = item.title,
                    tint = if (isFocused) RadionColors.AccentCyan else RadionColors.TextPrimary,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = item.iconType.uppercase(),
                    color = if (isFocused) RadionColors.AccentCyan else RadionColors.TextTertiary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column {
                Text(
                    text = item.title,
                    color = RadionColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = item.url.removePrefix("https://").removePrefix("www."),
                    color = RadionColors.TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun TvAddSiteCard(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    LiquidGlassSurface(
        shape = RoundedCornerShape(24.dp),
        isFocused = isFocused,
        focusedScale = 1.08f,
        focusedBorderColor = RadionColors.AccentGreen,
        modifier = Modifier
            .height(115.dp)
            .focusable(interactionSource = interactionSource)
            .clickable(interactionSource = interactionSource, indication = null) {
                onClick()
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Site",
                tint = if (isFocused) RadionColors.AccentGreen else RadionColors.TextSecondary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Add Site",
                color = if (isFocused) RadionColors.AccentGreen else RadionColors.TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun getIconForType(type: String): ImageVector {
    return when (type.lowercase()) {
        "youtube" -> Icons.Default.PlayArrow
        "netflix" -> Icons.Default.Movie
        "github" -> Icons.Default.Terminal
        else -> Icons.Default.Language
    }
}

@Composable
fun AddSiteDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Add Speed Dial Shortcut",
                color = RadionColors.TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (e.g. ESPN, Twitch)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = RadionColors.TextPrimary,
                        unfocusedTextColor = RadionColors.TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("URL (e.g. twitch.tv)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = RadionColors.TextPrimary,
                        unfocusedTextColor = RadionColors.TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (url.isNotBlank()) onAdd(title.ifBlank { url }, url) },
                colors = ButtonDefaults.buttonColors(containerColor = RadionColors.AccentCyan)
            ) {
                Text(text = "Add", color = androidx.compose.ui.graphics.Color.Black)
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = RadionColors.GlassSurface)
            ) {
                Text(text = "Cancel", color = RadionColors.TextPrimary)
            }
        },
        containerColor = androidx.compose.ui.graphics.Color(0xFF0F172A)
    )
}
