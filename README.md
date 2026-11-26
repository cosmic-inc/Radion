# ⚡ Radion Browser (v0.1-alpha)

**Radion** is a high-performance Android & Android TV browser built with **Mozilla GeckoView (WebRender GPU Acceleration)**, **Jetpack Compose + Compose for TV**, and **Android Room (SQLite)** with an **Apple VisionOS-inspired Liquid Glass** tactile interface.

---

## 🚀 Architecture Overview

1. **Mozilla GeckoView Core (Rust & C++)**:
   - Native Rust WebRender GPU compositing engine.
   - C++ HTTP/3 (QUIC) and media pipeline.
   - Enhanced Tracking Protection (Strict) and Total Cookie Protection.
   - 100% true native desktop mode (`USER_AGENT_MODE_DESKTOP` + `VIEWPORT_MODE_DESKTOP`).
   - Zero iframe hacks, zero CSS inversion filters, razor-sharp rendering.

2. **Kotlin & Jetpack Compose (Modern UI Stack)**:
   - 100% Kotlin with Jetpack Compose & Compose for TV (`androidx.tv.material3`, `androidx.tv.foundation`).
   - Dual UI auto-detection: launches **Android TV Spatial Mode** on TVs and **Mobile Chrome-Style Mode** on phones.
   - Tactile Liquid Glass styling: deep cosmic OLED gradients, translucent glass surfaces, specular borders, and spring focus feedback (`animateFloatAsState`).

3. **Android Room Database (SQLite)**:
   - Instant local storage for **Speed Dial Cards**, **Bookmarks**, **Browsing History**, and **Downloads**.
   - Pre-seeded with popular spatial portals (YouTube, Google, Netflix, GitHub, Reddit, Wikipedia).

4. **WebExtension Bridge (TypeScript)**:
   - Modular built-in WebExtension (`assets/extensions/radion_core/`) with TypeScript sources.
   - Registered directly via `GeckoRuntime.webExtensionController.ensureBuiltIn`.

5. **Android TV Spatial Navigation**:
   - Centered Web Frame with side margins showing glowing wallpaper.
   - Left Margin Pill: **Home, Tabs, Bookmarks**.
   - Right Margin Pill: **Downloads, History, Incognito, Settings**.
   - Smart Back Button: Pops up a 5-action glass bar (Back, Forward, Reload, Zoom, Home/Exit).
   - Real Spatial Virtual Mouse: D-Pad cursor overlay with synthetic `MotionEvent` injection.

---

## 📦 Building APKs

Automated GitHub Actions CI/CD builds release APKs for all target architectures:
- **`Radion-arm64-v8a`**: 64-bit Android smartphones, tablets, and 4K Android TVs.
- **`Radion-armeabi-v7a`**: 32-bit Android legacy devices and budget Android TV boxes.
- **`Radion-universal`**: Universal APK supporting all architectures.
