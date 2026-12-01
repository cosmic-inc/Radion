package org.helium.tv.browser

import android.app.Application
import android.os.Build
import android.util.Log
import org.helium.tv.browser.data.RadionDatabase
import org.helium.tv.browser.engine.GeckoEngineManager
import java.io.File

class RadionApplication : Application() {
    companion object {
        private const val TAG = "RadionApp"
        lateinit var instance: RadionApplication
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this

        // CRITICAL: GeckoView spawns isolated child processes (:tab, :gpu, :media).
        // Never initialize GeckoRuntime or Room DB inside a child process, or the
        // content process will crash and web pages will fail to load!
        if (!isMainProcess()) {
            return
        }

        Log.i(TAG, "Initializing Radion Browser v0.1.2-alpha with Mozilla GeckoView Engine...")

        // Initialize SQLite Room database
        RadionDatabase.getInstance(this)

        // Warm up Mozilla GeckoView Engine in the main process only
        try {
            GeckoEngineManager.getInstance(this).warmUp()
        } catch (t: Throwable) {
            Log.e(TAG, "Error warming up GeckoView engine", t)
        }
    }

    private fun isMainProcess(): Boolean {
        val processName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            getProcessName()
        } else {
            runCatching {
                File("/proc/self/cmdline").readText().trim('\u0000', ' ', '\n')
            }.getOrDefault(packageName)
        }
        return !processName.contains(":")
    }
}
