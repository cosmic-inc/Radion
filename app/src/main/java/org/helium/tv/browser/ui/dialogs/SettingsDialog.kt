package org.helium.tv.browser.ui.dialogs

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.helium.tv.browser.core.RadionRustCore
import org.helium.tv.browser.data.AddressBarPosition
import org.helium.tv.browser.data.AppThemeOption
import org.helium.tv.browser.data.SearchEngineOption
import org.helium.tv.browser.data.SettingsManager
import org.helium.tv.browser.data.UserAgentPreset
import org.helium.tv.browser.engine.GeckoEngineManager
import org.helium.tv.browser.ui.theme.LiquidGlassSurface
import org.helium.tv.browser.ui.theme.RadionColors

enum class AppUiMode(val label: String) {
    AUTO("Auto-Detect (TV / Mobile)"),
    TV("Android TV Spatial Mode"),
    MOBILE("Mobile Chrome Mode")
}

@Composable
fun SettingsDialog(
    currentUiMode: AppUiMode,
    onSelectUiMode: (AppUiMode) -> Unit,
    engine: GeckoEngineManager,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val settings = remember { SettingsManager.getInstance(context) }
    val activeTab = engine.activeTab.value

    var expandPrivacyAdvanced by remember { mutableStateOf(false) }
    var expandDisplayAdvanced by remember { mutableStateOf(false) }
    var expandSiteAdvanced by remember { mutableStateOf(false) }

    var showClearDataDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(28.dp),
            surfaceColor = Color(0xEC070D1A),
            borderBrush = RadionColors.GlassBorderBrush,
            elevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.88f)
                .padding(8.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = RadionColors.AccentCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Radion Settings",
                                color = RadionColors.TextPrimary,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Version 1.6 Horizon · Helium + Chrome Controls",
                                color = RadionColors.AccentCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = RadionColors.TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. GENERAL & SEARCH
                    SettingsCard(title = "General & Search", icon = Icons.Default.Search) {
                        Text(
                            text = "Default Search Engine",
                            color = RadionColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        SearchEngineOption.entries.forEach { option ->
                            SettingsRadioRow(
                                label = option.label,
                                selected = settings.searchEngine == option,
                                onClick = { settings.updateSearchEngine(option) }
                            )
                        }

                        if (settings.searchEngine == SearchEngineOption.CUSTOM) {
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = settings.customSearchUrl,
                                onValueChange = { settings.updateCustomSearchUrl(it) },
                                label = { Text("Search Template (use %s)") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = RadionColors.TextPrimary,
                                    unfocusedTextColor = RadionColors.TextPrimary,
                                    focusedBorderColor = RadionColors.AccentCyan
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsSwitchRow(
                            title = "Desktop Site Mode (Current Tab)",
                            subtitle = "Request desktop layout",
                            checked = activeTab?.isDesktop ?: settings.globalDesktopMode,
                            onCheckedChange = {
                                if (activeTab != null) {
                                    engine.toggleDesktopMode(activeTab)
                                } else {
                                    settings.updateGlobalDesktopMode(it)
                                }
                            }
                        )
                        SettingsSwitchRow(
                            title = "Global Desktop Mode",
                            subtitle = "Default all new tabs to Desktop Chrome",
                            checked = settings.globalDesktopMode,
                            onCheckedChange = {
                                settings.updateGlobalDesktopMode(it)
                                engine.applyRuntimeSettings()
                            }
                        )
                    }

                    // 2. PRIVACY & STEALTH AD-SHIELD
                    SettingsCard(title = "Privacy & Stealth Ad-Shield", icon = Icons.Default.Shield) {
                        SettingsSwitchRow(
                            title = "Stealth Ad & Tracker Blocker",
                            subtitle = "Silently block ads & trackers via Rust Core",
                            checked = settings.adBlockEnabled,
                            onCheckedChange = {
                                settings.updateAdBlockEnabled(it)
                                engine.applyRuntimeSettings()
                            }
                        )
                        SettingsSwitchRow(
                            title = "HTTPS-Only Mode",
                            subtitle = "Upgrade HTTP links to encrypted HTTPS",
                            checked = settings.httpsOnlyMode,
                            onCheckedChange = { settings.updateHttpsOnlyMode(it) }
                        )

                        ExpandableSectionHeader(
                            title = "Advanced Privacy",
                            expanded = expandPrivacyAdvanced,
                            onToggle = { expandPrivacyAdvanced = !expandPrivacyAdvanced }
                        )
                        AnimatedVisibility(visible = expandPrivacyAdvanced) {
                            Column {
                                SettingsSwitchRow(
                                    title = "Do Not Track",
                                    subtitle = "Send DNT header with requests",
                                    checked = settings.doNotTrack,
                                    onCheckedChange = { settings.updateDoNotTrack(it) }
                                )
                                SettingsSwitchRow(
                                    title = "Block Third-Party Cookies",
                                    subtitle = "Disable if Google Sign-in has issues",
                                    checked = settings.blockThirdPartyCookies,
                                    onCheckedChange = {
                                        settings.updateBlockThirdPartyCookies(it)
                                        engine.applyRuntimeSettings()
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { showClearDataDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RadionColors.AccentCoral.copy(alpha = 0.2f),
                                contentColor = RadionColors.AccentCoral
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Clear Browsing Data", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    // 3. DISPLAY & TV EXTREME MODE
                    SettingsCard(title = "Display & TV Extreme Mode", icon = Icons.Default.Palette) {
                        Text(
                            text = "Address Bar Location (Mobile)",
                            color = RadionColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        AddressBarPosition.entries.forEach { pos ->
                            SettingsRadioRow(
                                label = pos.label,
                                selected = settings.addressBarPosition == pos,
                                onClick = {
                                    settings.updateAddressBarPosition(pos)
                                    if (pos != AddressBarPosition.FLOATING) {
                                        settings.updateAddressBarOffset(0f, 0f)
                                    }
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Interface Mode",
                            color = RadionColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        AppUiMode.entries.forEach { mode ->
                            SettingsRadioRow(
                                label = mode.label,
                                selected = currentUiMode == mode,
                                onClick = { onSelectUiMode(mode) }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsSwitchRow(
                            title = "Force Dark Mode on Websites",
                            subtitle = "Prefer dark color scheme in GeckoView",
                            checked = settings.forceDarkWebsites,
                            onCheckedChange = {
                                settings.updateForceDarkWebsites(it)
                                engine.applyRuntimeSettings()
                            }
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "TV Frame Margin: ${settings.tvFrameMarginPercent}% (${if (settings.tvFrameMarginPercent == 0) "Fullscreen" else "Centered Frame"})",
                            color = RadionColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Slider(
                            value = settings.tvFrameMarginPercent.toFloat(),
                            onValueChange = { settings.updateTvFrameMarginPercent(it.toInt()) },
                            valueRange = 0f..20f,
                            colors = SliderDefaults.colors(
                                thumbColor = RadionColors.AccentCyan,
                                activeTrackColor = RadionColors.AccentCyan
                            )
                        )

                        Text(
                            text = "Text Scaling / Page Zoom: ${settings.textZoomPercent}%",
                            color = RadionColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Slider(
                            value = settings.textZoomPercent.toFloat(),
                            onValueChange = {
                                settings.updateTextZoomPercent(it.toInt())
                                engine.applyRuntimeSettings()
                            },
                            valueRange = 75f..200f,
                            colors = SliderDefaults.colors(
                                thumbColor = RadionColors.AccentCyan,
                                activeTrackColor = RadionColors.AccentCyan
                            )
                        )

                        ExpandableSectionHeader(
                            title = "Theme Style",
                            expanded = expandDisplayAdvanced,
                            onToggle = { expandDisplayAdvanced = !expandDisplayAdvanced }
                        )
                        AnimatedVisibility(visible = expandDisplayAdvanced) {
                            Column {
                                AppThemeOption.entries.forEach { theme ->
                                    SettingsRadioRow(
                                        label = theme.label,
                                        selected = settings.appTheme == theme,
                                        onClick = { settings.updateAppTheme(theme) }
                                    )
                                }
                            }
                        }
                    }

                    // 4. CONTROLS & CURSOR (TV)
                    SettingsCard(title = "Controls & Virtual Cursor (TV)", icon = Icons.Default.Speed) {
                        Text(
                            text = "Virtual Cursor Speed: ${String.format("%.1fx", settings.cursorSpeed)}",
                            color = RadionColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Slider(
                            value = settings.cursorSpeed,
                            onValueChange = { settings.updateCursorSpeed(it) },
                            valueRange = 0.5f..2.5f,
                            colors = SliderDefaults.colors(
                                thumbColor = RadionColors.AccentCyan,
                                activeTrackColor = RadionColors.AccentCyan
                            )
                        )
                        SettingsSwitchRow(
                            title = "Cursor Acceleration",
                            subtitle = "Smoothly ramp cursor speed on long D-Pad hold",
                            checked = settings.cursorAcceleration,
                            onCheckedChange = { settings.updateCursorAcceleration(it) }
                        )
                        Text(
                            text = "D-Pad Scroll Speed: ${String.format("%.1fx", settings.dpadScrollSpeed)}",
                            color = RadionColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Slider(
                            value = settings.dpadScrollSpeed,
                            onValueChange = { settings.updateDpadScrollSpeed(it) },
                            valueRange = 0.5f..2.5f,
                            colors = SliderDefaults.colors(
                                thumbColor = RadionColors.AccentCyan,
                                activeTrackColor = RadionColors.AccentCyan
                            )
                        )
                    }

                    // 5. DOWNLOADS & SITE SETTINGS
                    SettingsCard(title = "Downloads & Site Settings", icon = Icons.Default.DesktopWindows) {
                        SettingsSwitchRow(
                            title = "Ask where to save downloads",
                            subtitle = "Default: /sdcard/Download/",
                            checked = settings.askWhereToSave,
                            onCheckedChange = { settings.updateAskWhereToSave(it) }
                        )
                        SettingsSwitchRow(
                            title = "JavaScript Enabled",
                            subtitle = "Required for YouTube, Google AI Mode & modern apps",
                            checked = settings.javascriptEnabled,
                            onCheckedChange = {
                                settings.updateJavascriptEnabled(it)
                                engine.applyRuntimeSettings()
                            }
                        )
                        SettingsSwitchRow(
                            title = "Pop-up Blocker",
                            subtitle = "Block unwanted blank pop-up tabs",
                            checked = settings.popupBlockerEnabled,
                            onCheckedChange = { settings.updatePopupBlockerEnabled(it) }
                        )

                        ExpandableSectionHeader(
                            title = "User-Agent Preset (Google AI Mode)",
                            expanded = expandSiteAdvanced,
                            onToggle = { expandSiteAdvanced = !expandSiteAdvanced }
                        )
                        AnimatedVisibility(visible = expandSiteAdvanced) {
                            Column {
                                UserAgentPreset.entries.forEach { preset ->
                                    SettingsRadioRow(
                                        label = preset.label,
                                        selected = settings.userAgentPreset == preset,
                                        onClick = {
                                            settings.updateUserAgentPreset(preset)
                                            engine.applyRuntimeSettings()
                                            Toast.makeText(context, "User-Agent updated; reload tab to apply", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 6. ABOUT & VERSION
                    SettingsCard(title = "About Radion", icon = Icons.Default.Info) {
                        Text(
                            text = "Version 1.6 Horizon",
                            color = RadionColors.AccentCyan,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Engine: Mozilla GeckoView 125 (WebRender)\nNative Core: ${RadionRustCore.engineInfo()}",
                            color = RadionColors.TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { showResetConfirmDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RadionColors.GlassSurfaceHover,
                                contentColor = RadionColors.TextPrimary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Reset All Settings to Default", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    if (showClearDataDialog) {
        ClearBrowsingDataDialog(
            onDismiss = { showClearDataDialog = false },
            onConfirm = { cache, cookies, history ->
                engine.clearBrowsingData(cache, cookies, history)
                Toast.makeText(context, "Selected browsing data cleared", Toast.LENGTH_SHORT).show()
                showClearDataDialog = false
            }
        )
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text("Reset All Settings?", color = RadionColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "All Radion preferences (Search Engine, Theme, Frame Margin, User-Agent, Privacy) will be restored to defaults.",
                    color = RadionColors.TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        settings.resetAllToDefaults()
                        engine.applyRuntimeSettings()
                        Toast.makeText(context, "Settings reset to default", Toast.LENGTH_SHORT).show()
                        showResetConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RadionColors.AccentCoral)
                ) {
                    Text("Reset", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Button(
                    onClick = { showResetConfirmDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = RadionColors.GlassSurface)
                ) {
                    Text("Cancel", color = RadionColors.TextPrimary)
                }
            },
            containerColor = Color(0xFF0A1124)
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0x18FFFFFF))
            .border(1.dp, RadionColors.GlassBorder, RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = RadionColors.AccentCyan, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                color = RadionColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(text = title, color = RadionColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = RadionColors.TextSecondary, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = RadionColors.AccentCyan
            )
        )
    }
}

@Composable
private fun SettingsRadioRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    selected -> RadionColors.AccentCyan.copy(alpha = 0.16f)
                    isFocused -> RadionColors.GlassSurfaceHover
                    else -> Color(0x0DFFFFFF)
                }
            )
            .border(
                width = 1.dp,
                color = if (selected || isFocused) RadionColors.AccentCyan else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .focusable(interactionSource = interactionSource)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(if (selected) RadionColors.AccentCyan else Color.Transparent)
                .border(1.5.dp, if (selected) RadionColors.AccentCyan else RadionColors.TextSecondary, RoundedCornerShape(7.dp))
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            color = if (selected) RadionColors.TextPrimary else RadionColors.TextSecondary,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun ExpandableSectionHeader(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onToggle() }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = RadionColors.AccentCyan,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Icon(
            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = null,
            tint = RadionColors.AccentCyan,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ClearBrowsingDataDialog(
    onDismiss: () -> Unit,
    onConfirm: (clearCache: Boolean, clearCookies: Boolean, clearHistory: Boolean) -> Unit
) {
    var clearCache by remember { mutableStateOf(true) }
    var clearCookies by remember { mutableStateOf(false) }
    var clearHistory by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Clear Browsing Data", color = RadionColors.TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                ClearCheckboxRow("Cached images & files", clearCache) { clearCache = it }
                ClearCheckboxRow("Cookies & site data", clearCookies) { clearCookies = it }
                ClearCheckboxRow("Browsing history", clearHistory) { clearHistory = it }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(clearCache, clearCookies, clearHistory) },
                colors = ButtonDefaults.buttonColors(containerColor = RadionColors.AccentCoral)
            ) {
                Text("Clear Now", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = RadionColors.GlassSurface)
            ) {
                Text("Cancel", color = RadionColors.TextPrimary)
            }
        },
        containerColor = Color(0xFF0A1124)
    )
}

@Composable
private fun ClearCheckboxRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = RadionColors.AccentCyan)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, color = RadionColors.TextPrimary, fontSize = 13.sp)
    }
}
