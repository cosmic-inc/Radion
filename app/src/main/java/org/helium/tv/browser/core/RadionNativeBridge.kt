package org.helium.tv.browser.core

import android.util.Log

/**
 * High-speed JNI bridge connecting Kotlin & Java to Rust & C++ engines.
 */
object RadionNativeBridge {
    private const val TAG = "RadionNativeBridge"

    init {
        try {
            System.loadLibrary("helium_adblock") // Rust
            System.loadLibrary("helium_native")  // C++
            nativeInitRenderAccel()
            Log.i(TAG, "Loaded Radion Rust and C++ native engines successfully.")
        } catch (t: Throwable) {
            Log.w(TAG, "Could not load native libraries (will use fallback)", t)
        }
    }

    // Rust exports
    @JvmStatic
    external fun nativeParseInput(input: String, engine: String): String

    @JvmStatic
    external fun nativePurgeCache(): Long

    // C++ exports
    @JvmStatic
    external fun nativeInitRenderAccel()

    @JvmStatic
    external fun nativeRecordFrame()

    @JvmStatic
    external fun nativeGetFps(): Double

    @JvmStatic
    external fun nativeUpdateTouch(x: Float, y: Float, timestampNs: Long)

    @JvmStatic
    fun parseInputSafe(input: String, engine: String): String {
        return try {
            nativeParseInput(input, engine)
        } catch (t: Throwable) {
            // Fallback if JNI not available
            input.trim()
        }
    }

    @JvmStatic
    fun purgeMemoryCache(): Long {
        return try {
            nativePurgeCache()
        } catch (t: Throwable) {
            0L
        }
    }

    @JvmStatic
    fun recordFrame() {
        try {
            nativeRecordFrame()
        } catch (ignored: Throwable) {}
    }

    @JvmStatic
    fun getCurrentFps(): Double {
        return try {
            nativeGetFps()
        } catch (t: Throwable) {
            60.0
        }
    }
}
