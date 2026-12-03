package org.helium.tv.browser.search

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.helium.tv.browser.core.RadionRustCore
import org.helium.tv.browser.data.SearchEngineOption
import org.helium.tv.browser.data.SettingsManager
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object SearchSuggestionService {

    suspend fun getSuggestions(query: String): List<String> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()

        try {
            val encoded = URLEncoder.encode(trimmed, "UTF-8")
            val endpoint = "https://suggestqueries.google.com/complete/search?client=firefox&q=$encoded"
            val conn = URL(endpoint).openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 3000
            conn.readTimeout = 3000
            conn.setRequestProperty(
                "User-Agent",
                "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
            )

            if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                val jsonText = conn.inputStream.bufferedReader().use { it.readText() }
                val rootArray = JSONArray(jsonText)
                if (rootArray.length() >= 2) {
                    val suggestionsArray = rootArray.getJSONArray(1)
                    val result = mutableListOf<String>()
                    val max = minOf(suggestionsArray.length(), 6)
                    for (i in 0 until max) {
                        result.add(suggestionsArray.getString(i))
                    }
                    return@withContext result
                }
            }
        } catch (ignored: Exception) {}

        emptyList()
    }

    /**
     * Resolves user input into a URL, handling Quickbangs, aliases, HTTPS-Only setting,
     * and the user's selected default Search Engine.
     */
    fun resolveUrl(input: String, settings: SettingsManager? = null): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return "https://www.google.com"

        if (trimmed.equals("about:radion", ignoreCase = true)) {
            return "resource://android/assets/pages/radion_about.html"
        }

        // If default search engine is Google and HTTPS-Only is enabled, Rust Core can resolve directly
        val useRustDirect = settings == null ||
            (settings.searchEngine == SearchEngineOption.GOOGLE && settings.httpsOnlyMode)
        if (useRustDirect) {
            RadionRustCore.resolveUrl(trimmed)?.let { return it }
        }

        // 1. Quickbang search shortcuts
        if (trimmed.startsWith("!")) {
            val parts = trimmed.split(" ", limit = 2)
            val bang = parts[0].lowercase()
            val query = if (parts.size > 1) parts[1].trim() else ""
            val encoded = URLEncoder.encode(query, "UTF-8")

            return when (bang) {
                "!yt", "!youtube" -> "https://www.youtube.com/results?search_query=$encoded"
                "!g", "!google" -> "https://www.google.com/search?q=$encoded"
                "!b", "!bing" -> "https://www.bing.com/search?q=$encoded"
                "!gh", "!github" -> "https://github.com/search?q=$encoded"
                "!w", "!wiki" -> "https://en.wikipedia.org/wiki/Special:Search?search=$encoded"
                "!ddg" -> "https://duckduckgo.com/?q=$encoded"
                "!r", "!reddit" -> "https://www.reddit.com/search/?q=$encoded"
                else -> buildConfiguredSearchUrl(trimmed, settings)
            }
        }

        // 2. Direct popular aliases
        when (trimmed.lowercase()) {
            "google", "google.com" -> return "https://www.google.com"
            "youtube", "youtube.com" -> return "https://www.youtube.com"
            "github", "github.com" -> return "https://github.com"
            "wikipedia", "wikipedia.org" -> return "https://www.wikipedia.org"
            "reddit", "reddit.com" -> return "https://www.reddit.com"
            "netflix", "netflix.com" -> return "https://www.netflix.com"
            "bing", "bing.com" -> return "https://www.bing.com"
        }

        // 3. Protocol handling + optional HTTPS-Only upgrade
        if (trimmed.startsWith("http://", ignoreCase = true)) {
            val host = runCatching { Uri.parse(trimmed).host }.getOrNull() ?: ""
            val isLocal = host == "localhost" || host == "127.0.0.1" || host.startsWith("192.168.")
            val upgradeHttps = settings?.httpsOnlyMode ?: true
            return if (isLocal || !upgradeHttps) {
                trimmed
            } else {
                "https://" + trimmed.substring(7)
            }
        }

        if (trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("about:") ||
            trimmed.startsWith("resource://")
        ) {
            return trimmed
        }

        // 4. Domain heuristic: contains dot and no whitespace
        val isDomain = trimmed.contains(".") &&
            !trimmed.contains(" ") &&
            trimmed.indexOf(".") > 0 &&
            trimmed.indexOf(".") < trimmed.length - 1

        if (isDomain) {
            return "https://$trimmed"
        }

        // 5. Fallback to configured Search Engine
        return buildConfiguredSearchUrl(trimmed, settings)
    }

    private fun buildConfiguredSearchUrl(query: String, settings: SettingsManager?): String {
        val encoded = URLEncoder.encode(query, "UTF-8")
        return settings?.buildSearchUrl(encoded) ?: "https://www.google.com/search?q=$encoded"
    }
}
