package org.helium.tv.browser.core

import android.util.Log

/**
 * Bridge to the native Rust Core library (libradion_rust_core.so).
 * Provides high-speed URL classification, Quickbang routing, and ad/tracker filtering.
 */
object RadionRustCore {
    private const val TAG = "RadionRustCore"

    @Volatile
    var isNativeLoaded: Boolean = false
        private set

    init {
        try {
            System.loadLibrary("radion_rust_core")
            isNativeLoaded = true
            Log.i(TAG, "Loaded native Rust core: ${nativeEngineInfo()}")
        } catch (t: Throwable) {
            isNativeLoaded = false
            Log.w(TAG, "Native Rust core not loaded, using Kotlin fallback", t)
        }
    }

    private external fun nativeResolveUrl(input: String): String
    private external fun nativeShouldBlockUrl(url: String): Boolean
    private external fun nativeEngineInfo(): String

    fun resolveUrl(input: String): String? {
        if (!isNativeLoaded) return null
        return try {
            nativeResolveUrl(input)
        } catch (t: Throwable) {
            Log.w(TAG, "nativeResolveUrl failed", t)
            null
        }
    }

    fun shouldBlockUrl(url: String): Boolean {
        if (!isNativeLoaded) return false
        return try {
            nativeShouldBlockUrl(url)
        } catch (t: Throwable) {
            false
        }
    }

    fun engineInfo(): String {
        if (!isNativeLoaded) return "Kotlin Fallback Core"
        return try {
            nativeEngineInfo()
        } catch (t: Throwable) {
            "Kotlin Fallback Core"
        }
    }
}
