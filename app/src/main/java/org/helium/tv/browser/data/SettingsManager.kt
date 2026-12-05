package org.helium.tv.browser.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class SearchEngineOption(val label: String, val template: String) {
    GOOGLE("Google", "https://www.google.com/search?q=%s"),
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q=%s"),
    BRAVE("Brave Search", "https://search.brave.com/search?q=%s"),
    BING("Bing", "https://www.bing.com/search?q=%s"),
    CUSTOM("Custom URL", "")
}

enum class UserAgentPreset(val label: String, val mobileUa: String, val desktopUa: String) {
    MODERN_MOBILE(
        "Modern Mobile (Google AI Mode)",
        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36",
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    ),
    DESKTOP_CHROME(
        "Desktop Chrome 131",
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36",
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    ),
    FIREFOX_ANDROID(
        "Firefox Android",
        "Mozilla/5.0 (Android 14; Mobile; rv:132.0) Gecko/132.0 Firefox/132.0",
        "Mozilla/5.0 (X11; Linux x86_64; rv:132.0) Gecko/20100101 Firefox/132.0"
    ),
    ANDROID_TV(
        "Android TV",
        "Mozilla/5.0 (Linux; Android 14; SHIELD Android TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36",
        "Mozilla/5.0 (Linux; Android 14; SHIELD Android TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    )
}

enum class AppThemeOption(val label: String) {
    COSMIC_GLASS("Cosmic Glass"),
    DARK("Dark"),
    AMOLED_BLACK("Pitch Black AMOLED"),
    LIGHT("Light")
}

enum class AddressBarPosition(val label: String) {
    BOTTOM("Bottom Dock (One-Handed)"),
    TOP("Top Bar (Classic)"),
    FLOATING("Free-Floating (Drag Anywhere)")
}

class SettingsManager private constructor(context: Context) {

    companion object {
        private const val PREFS_NAME = "radion_settings_prefs"

        @Volatile
        private var instance: SettingsManager? = null

        fun getInstance(context: Context): SettingsManager {
            return instance ?: synchronized(this) {
                instance ?: SettingsManager(context.applicationContext).also { instance = it }
            }
        }
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // 1. General & Search
    var searchEngine by mutableStateOf(
        runCatching {
            SearchEngineOption.valueOf(
                prefs.getString("search_engine", SearchEngineOption.GOOGLE.name) ?: SearchEngineOption.GOOGLE.name
            )
        }.getOrDefault(SearchEngineOption.GOOGLE)
    )
        private set

    var customSearchUrl by mutableStateOf(
        prefs.getString("custom_search_url", "https://www.google.com/search?q=%s")
            ?: "https://www.google.com/search?q=%s"
    )
        private set

    var globalDesktopMode by mutableStateOf(prefs.getBoolean("global_desktop_mode", false))
        private set

    // 2. Privacy & Stealth Ad-Shield
    var adBlockEnabled by mutableStateOf(prefs.getBoolean("ad_block_enabled", true))
        private set

    var httpsOnlyMode by mutableStateOf(prefs.getBoolean("https_only_mode", true))
        private set

    var doNotTrack by mutableStateOf(prefs.getBoolean("do_not_track", true))
        private set

    var blockThirdPartyCookies by mutableStateOf(prefs.getBoolean("block_third_party_cookies", false))
        private set

    // 3. Display & TV Extreme Mode
    var appTheme by mutableStateOf(
        runCatching {
            AppThemeOption.valueOf(
                prefs.getString("app_theme", AppThemeOption.COSMIC_GLASS.name) ?: AppThemeOption.COSMIC_GLASS.name
            )
        }.getOrDefault(AppThemeOption.COSMIC_GLASS)
    )
        private set

    var forceDarkWebsites by mutableStateOf(prefs.getBoolean("force_dark_websites", false))
        private set

    var tvFrameMarginPercent by mutableIntStateOf(prefs.getInt("tv_frame_margin_percent", 6))
        private set

    var textZoomPercent by mutableIntStateOf(prefs.getInt("text_zoom_percent", 100))
        private set

    var addressBarPosition by mutableStateOf(
        runCatching {
            AddressBarPosition.valueOf(
                prefs.getString("address_bar_position", AddressBarPosition.BOTTOM.name)
                    ?: AddressBarPosition.BOTTOM.name
            )
        }.getOrDefault(AddressBarPosition.BOTTOM)
    )
        private set

    var addressBarOffsetX by mutableFloatStateOf(prefs.getFloat("address_bar_offset_x", 0f))
        private set

    var addressBarOffsetY by mutableFloatStateOf(prefs.getFloat("address_bar_offset_y", 0f))
        private set

    // 4. Controls & Cursor (TV)
    var cursorSpeed by mutableFloatStateOf(prefs.getFloat("cursor_speed", 1.0f))
        private set

    var cursorAcceleration by mutableStateOf(prefs.getBoolean("cursor_acceleration", true))
        private set

    var dpadScrollSpeed by mutableFloatStateOf(prefs.getFloat("dpad_scroll_speed", 1.0f))
        private set

    // 5. Downloads & Site Settings
    var askWhereToSave by mutableStateOf(prefs.getBoolean("ask_where_to_save", false))
        private set

    var javascriptEnabled by mutableStateOf(prefs.getBoolean("javascript_enabled", true))
        private set

    var popupBlockerEnabled by mutableStateOf(prefs.getBoolean("popup_blocker_enabled", true))
        private set

    var userAgentPreset by mutableStateOf(
        runCatching {
            UserAgentPreset.valueOf(
                prefs.getString("user_agent_preset", UserAgentPreset.MODERN_MOBILE.name)
                    ?: UserAgentPreset.MODERN_MOBILE.name
            )
        }.getOrDefault(UserAgentPreset.MODERN_MOBILE)
    )
        private set

    fun updateSearchEngine(option: SearchEngineOption) {
        searchEngine = option
        prefs.edit().putString("search_engine", option.name).apply()
    }

    fun updateCustomSearchUrl(url: String) {
        customSearchUrl = url
        prefs.edit().putString("custom_search_url", url).apply()
    }

    fun updateGlobalDesktopMode(enabled: Boolean) {
        globalDesktopMode = enabled
        prefs.edit().putBoolean("global_desktop_mode", enabled).apply()
    }

    fun updateAdBlockEnabled(enabled: Boolean) {
        adBlockEnabled = enabled
        prefs.edit().putBoolean("ad_block_enabled", enabled).apply()
    }

    fun updateHttpsOnlyMode(enabled: Boolean) {
        httpsOnlyMode = enabled
        prefs.edit().putBoolean("https_only_mode", enabled).apply()
    }

    fun updateDoNotTrack(enabled: Boolean) {
        doNotTrack = enabled
        prefs.edit().putBoolean("do_not_track", enabled).apply()
    }

    fun updateBlockThirdPartyCookies(enabled: Boolean) {
        blockThirdPartyCookies = enabled
        prefs.edit().putBoolean("block_third_party_cookies", enabled).apply()
    }

    fun updateAppTheme(theme: AppThemeOption) {
        appTheme = theme
        prefs.edit().putString("app_theme", theme.name).apply()
    }

    fun updateForceDarkWebsites(enabled: Boolean) {
        forceDarkWebsites = enabled
        prefs.edit().putBoolean("force_dark_websites", enabled).apply()
    }

    fun updateTvFrameMarginPercent(percent: Int) {
        val clamped = percent.coerceIn(0, 20)
        tvFrameMarginPercent = clamped
        prefs.edit().putInt("tv_frame_margin_percent", clamped).apply()
    }

    fun updateTextZoomPercent(percent: Int) {
        val clamped = percent.coerceIn(75, 200)
        textZoomPercent = clamped
        prefs.edit().putInt("text_zoom_percent", clamped).apply()
    }

    fun updateAddressBarPosition(pos: AddressBarPosition) {
        addressBarPosition = pos
        prefs.edit().putString("address_bar_position", pos.name).apply()
    }

    fun updateAddressBarOffset(x: Float, y: Float) {
        addressBarOffsetX = x
        addressBarOffsetY = y
        prefs.edit()
            .putFloat("address_bar_offset_x", x)
            .putFloat("address_bar_offset_y", y)
            .apply()
    }

    fun cycleAddressBarPosition(): AddressBarPosition {
        val next = when (addressBarPosition) {
            AddressBarPosition.BOTTOM -> AddressBarPosition.TOP
            AddressBarPosition.TOP -> AddressBarPosition.FLOATING
            AddressBarPosition.FLOATING -> AddressBarPosition.BOTTOM
        }
        updateAddressBarPosition(next)
        return next
    }

    fun updateCursorSpeed(speed: Float) {
        cursorSpeed = speed.coerceIn(0.5f, 2.5f)
        prefs.edit().putFloat("cursor_speed", cursorSpeed).apply()
    }

    fun updateCursorAcceleration(enabled: Boolean) {
        cursorAcceleration = enabled
        prefs.edit().putBoolean("cursor_acceleration", enabled).apply()
    }

    fun updateDpadScrollSpeed(speed: Float) {
        dpadScrollSpeed = speed.coerceIn(0.5f, 2.5f)
        prefs.edit().putFloat("dpad_scroll_speed", dpadScrollSpeed).apply()
    }

    fun updateAskWhereToSave(enabled: Boolean) {
        askWhereToSave = enabled
        prefs.edit().putBoolean("ask_where_to_save", enabled).apply()
    }

    fun updateJavascriptEnabled(enabled: Boolean) {
        javascriptEnabled = enabled
        prefs.edit().putBoolean("javascript_enabled", enabled).apply()
    }

    fun updatePopupBlockerEnabled(enabled: Boolean) {
        popupBlockerEnabled = enabled
        prefs.edit().putBoolean("popup_blocker_enabled", enabled).apply()
    }

    fun updateUserAgentPreset(preset: UserAgentPreset) {
        userAgentPreset = preset
        prefs.edit().putString("user_agent_preset", preset.name).apply()
    }

    fun resetAllToDefaults() {
        prefs.edit().clear().apply()
        searchEngine = SearchEngineOption.GOOGLE
        customSearchUrl = "https://www.google.com/search?q=%s"
        globalDesktopMode = false
        adBlockEnabled = true
        httpsOnlyMode = true
        doNotTrack = true
        blockThirdPartyCookies = false
        appTheme = AppThemeOption.COSMIC_GLASS
        forceDarkWebsites = false
        tvFrameMarginPercent = 6
        textZoomPercent = 100
        addressBarPosition = AddressBarPosition.BOTTOM
        addressBarOffsetX = 0f
        addressBarOffsetY = 0f
        cursorSpeed = 1.0f
        cursorAcceleration = true
        dpadScrollSpeed = 1.0f
        askWhereToSave = false
        javascriptEnabled = true
        popupBlockerEnabled = true
        userAgentPreset = UserAgentPreset.MODERN_MOBILE
    }

    fun buildSearchUrl(encodedQuery: String): String {
        val template = if (searchEngine == SearchEngineOption.CUSTOM) {
            customSearchUrl.ifBlank { SearchEngineOption.GOOGLE.template }
        } else {
            searchEngine.template
        }
        return if (template.contains("%s")) {
            template.replace("%s", encodedQuery)
        } else {
            "$template$encodedQuery"
        }
    }

    fun effectiveUserAgent(isDesktop: Boolean): String {
        return if (isDesktop) userAgentPreset.desktopUa else userAgentPreset.mobileUa
    }
}
