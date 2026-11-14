package org.helium.tv.browser.core;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.webkit.WebView;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Radion Super-Browser Master Java Controller.
 * Coordinates multi-threading, hardware acceleration, memory cache purging,
 * download streams, and Android runtime permissions.
 */
public class BrowserMasterController {
    private static final String TAG = "RadionMasterController";
    private static volatile BrowserMasterController instance;

    private final Context context;
    private final ExecutorService backgroundExecutor;
    private final Handler mainHandler;

    public interface DownloadCallback {
        void onProgress(int percent);
        void onComplete(File file);
        void onError(Exception e);
    }

    private BrowserMasterController(Context context) {
        this.context = context.getApplicationContext();
        this.backgroundExecutor = Executors.newFixedThreadPool(4);
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public static BrowserMasterController getInstance(Context context) {
        if (instance == null) {
            synchronized (BrowserMasterController.class) {
                if (instance == null) {
                    instance = new BrowserMasterController(context);
                }
            }
        }
        return instance;
    }

    public void runInBackground(Runnable task) {
        backgroundExecutor.execute(task);
    }

    public void runOnMain(Runnable task) {
        mainHandler.post(task);
    }

    /**
     * Purges WebView disk and memory cache and informs Rust memory optimizer.
     */
    public void purgeMemoryCache(WebView webView, Runnable onCompleted) {
        runInBackground(() -> {
            try {
                // Invalidate native memory
                RadionNativeBridge.purgeMemoryCache();

                runOnMain(() -> {
                    if (webView != null) {
                        webView.clearCache(true);
                        webView.clearHistory();
                        webView.clearFormData();
                    }
                    Log.d(TAG, "Radion memory cache purged successfully.");
                    if (onCompleted != null) {
                        onCompleted.run();
                    }
                });
            } catch (Throwable t) {
                Log.w(TAG, "Error purging memory cache", t);
            }
        });
    }

    /**
     * High-speed multithreaded download stream manager.
     */
    public void downloadStream(String downloadUrl, String fileName, DownloadCallback callback) {
        runInBackground(() -> {
            HttpURLConnection conn = null;
            InputStream in = null;
            FileOutputStream out = null;
            try {
                URL url = new URL(downloadUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14; RadionBrowser) AppleWebKit/537.36");
                conn.connect();

                int fileLength = conn.getContentLength();
                File downloadDir = new File(context.getFilesDir(), "downloads");
                if (!downloadDir.exists()) {
                    downloadDir.mkdirs();
                }

                File destFile = new File(downloadDir, fileName);
                in = conn.getInputStream();
                out = new FileOutputStream(destFile);

                byte[] buffer = new byte[8192];
                long total = 0;
                int count;
                while ((count = in.read(buffer)) != -1) {
                    total += count;
                    out.write(buffer, 0, count);
                    if (fileLength > 0 && callback != null) {
                        int progress = (int) (total * 100 / fileLength);
                        runOnMain(() -> callback.onProgress(progress));
                    }
                }

                out.flush();
                if (callback != null) {
                    runOnMain(() -> callback.onComplete(destFile));
                }
            } catch (Exception e) {
                Log.e(TAG, "Download failed for " + downloadUrl, e);
                if (callback != null) {
                    runOnMain(() -> callback.onError(e));
                }
            } finally {
                try {
                    if (out != null) out.close();
                    if (in != null) in.close();
                    if (conn != null) conn.disconnect();
                } catch (Exception ignored) {}
            }
        });
    }

    /**
     * Checks and requests critical browser permissions (Mic for Voice Search, Storage for downloads).
     */
    public boolean checkAndRequestPermissions(Activity activity, int requestCode) {
        String[] required = new String[] {
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE
        };

        boolean allGranted = true;
        for (String perm : required) {
            if (ContextCompat.checkSelfPermission(activity, perm) != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
                break;
            }
        }

        if (!allGranted) {
            ActivityCompat.requestPermissions(activity, required, requestCode);
            return false;
        }
        return true;
    }
}
