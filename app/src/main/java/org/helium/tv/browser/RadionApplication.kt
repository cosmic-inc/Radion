package org.helium.tv.browser

import android.app.Application
import android.util.Log
import org.helium.tv.browser.data.RadionDatabase
import org.helium.tv.browser.engine.GeckoEngineManager

class RadionApplication : Application() {
    companion object {
        private const val TAG = "RadionApp"
        lateinit var instance: RadionApplication
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        Log.i(TAG, "Initializing Radion Browser v0.1-alpha with Mozilla GeckoView Engine...")

        // Initialize SQLite Room database
        RadionDatabase.getInstance(this)

        // Warm up Mozilla GeckoView Engine (WebRender, HTTP/3, Tracking Protection)
        try {
            GeckoEngineManager.getInstance(this).warmUp()
        } catch (t: Throwable) {
            Log.e(TAG, "Error warming up GeckoView engine", t)
        }
    }
}
