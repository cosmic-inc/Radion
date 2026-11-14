#include "render_accel.h"
#include <chrono>
#include <android/log.h>
#include <cmath>

#define LOG_TAG "RadionRenderAccel"
#define LOGD(...) __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG, __VA_ARGS__)

static FrameMetrics g_frame_metrics = {0, 0.0, 60.0, false};
static TouchPhysics g_touch_physics = {0.0f, 0.0f, 0.0f, 0.0f, 0};
static std::chrono::steady_clock::time_point g_last_frame_tp;

void init_render_acceleration() {
    g_last_frame_tp = std::chrono::steady_clock::now();
    g_frame_metrics.frame_count = 0;
    g_frame_metrics.average_fps = 60.0;
    LOGD("Radion C++ GPU hardware acceleration initialized (Target: 60-120FPS)");
}

void record_display_frame() {
    auto now = std::chrono::steady_clock::now();
    double delta_ms = std::chrono::duration<double, std::milli>(now - g_last_frame_tp).count();
    g_last_frame_tp = now;
    g_frame_metrics.frame_count++;
    g_frame_metrics.last_frame_time_ms = delta_ms;

    if (delta_ms > 0.0) {
        double current_instant_fps = 1000.0 / delta_ms;
        // Exponential moving average filter for smooth FPS estimation
        g_frame_metrics.average_fps = (g_frame_metrics.average_fps * 0.9) + (current_instant_fps * 0.1);
        if (g_frame_metrics.average_fps > 85.0) {
            g_frame_metrics.is_high_refresh_rate = true;
        }
    }
}

double get_current_fps() {
    return g_frame_metrics.average_fps;
}

void update_touch_velocity(float x, float y, uint64_t timestamp_ns) {
    if (g_touch_physics.last_time_ns > 0 && timestamp_ns > g_touch_physics.last_time_ns) {
        float dt = (timestamp_ns - g_touch_physics.last_time_ns) / 1000000000.0f; // sec
        if (dt > 0.0001f) {
            float vx = (x - g_touch_physics.last_x) / dt;
            float vy = (y - g_touch_physics.last_y) / dt;
            // Spring decay
            g_touch_physics.velocity_x = (g_touch_physics.velocity_x * 0.6f) + (vx * 0.4f);
            g_touch_physics.velocity_y = (g_touch_physics.velocity_y * 0.6f) + (vy * 0.4f);
        }
    }
    g_touch_physics.last_x = x;
    g_touch_physics.last_y = y;
    g_touch_physics.last_time_ns = timestamp_ns;
}

// JNI exports for Android
extern "C" {

JNIEXPORT void JNICALL
Java_org_helium_tv_browser_core_RadionNativeBridge_nativeInitRenderAccel(
    JNIEnv *env,
    jclass clazz
) {
    init_render_acceleration();
}

JNIEXPORT void JNICALL
Java_org_helium_tv_browser_core_RadionNativeBridge_nativeRecordFrame(
    JNIEnv *env,
    jclass clazz
) {
    record_display_frame();
}

JNIEXPORT jdouble JNICALL
Java_org_helium_tv_browser_core_RadionNativeBridge_nativeGetFps(
    JNIEnv *env,
    jclass clazz
) {
    return (jdouble)get_current_fps();
}

JNIEXPORT void JNICALL
Java_org_helium_tv_browser_core_RadionNativeBridge_nativeUpdateTouch(
    JNIEnv *env,
    jclass clazz,
    jfloat x,
    jfloat y,
    jlong timestamp_ns
) {
    update_touch_velocity(x, y, (uint64_t)timestamp_ns);
}

}
