#ifndef RADION_RENDER_ACCEL_H
#define RADION_RENDER_ACCEL_H

#include <jni.h>
#include <cstdint>

#ifdef __cplusplus
extern "C" {
#endif

// Frame pacing statistics & GPU compositing timing
struct FrameMetrics {
    uint64_t frame_count;
    double last_frame_time_ms;
    double average_fps;
    bool is_high_refresh_rate; // 90Hz / 120Hz detection
};

// Smooth touch physics tracker
struct TouchPhysics {
    float last_x;
    float last_y;
    float velocity_x;
    float velocity_y;
    uint64_t last_time_ns;
};

void init_render_acceleration();
void record_display_frame();
double get_current_fps();
void update_touch_velocity(float x, float y, uint64_t timestamp_ns);

#ifdef __cplusplus
}
#endif

#endif // RADION_RENDER_ACCEL_H
