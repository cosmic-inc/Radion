# ⚡ Radion: Helium-Grade 6-Language Super-Browser

**Radion** is a high-performance, ultra-secure mobile and TV super-browser engineered with a **6-language multi-tier architecture** (**Rust**, **C++**, **Java**, **Kotlin**, **Python**, and **Ruby**), powered by an **Apple Liquid Glass** tactile UI built with **React**, **TypeScript**, **Tailwind CSS**, and **Framer Motion**.

---

## 🚀 6-Language Architecture Breakdown

1. **🦀 RUST (`app/src/main/rust/src/radion_core.rs`)**:
   - Ultra-fast URL parser and Quickbang router (`!yt`, `!g`, `!gh`, `!w`, `!ddg`).
   - In-memory autocomplete suggestion indexer.
   - Zero-latency Ad/Tracker blocker rule matching engine (`matcher.rs`).
   - Native memory optimization purger.

2. **⚡ C++ NDK (`app/src/main/cpp/render_accel.cpp`)**:
   - 60–120 FPS high-refresh rate frame pacer and display timer.
   - Hardware-accelerated GPU canvas compositing hook.
   - Smooth touch velocity physics with spring damping.

3. **☕ JAVA (`app/src/main/java/org/helium/tv/browser/core/BrowserMasterController.java`)**:
   - Master orchestrator for background multi-threading (4-worker executor).
   - Multithreaded download stream manager with progress callbacks.
   - Cache memory purger coordinating Android WebView and native buffers.
   - Android runtime permission coordinator.

4. **📱 KOTLIN (`app/src/main/java/org/helium/tv/browser/MainActivity.kt`)**:
   - Android activity lifecycle and multi-tab state manager.
   - Hardened Chromium WebView configuration (SafeBrowsing, cookie isolation, HTTPS Everywhere).
   - Free-movable drag physics and resizable Pill Omnibox (`mini`, `normal`, `wide`).
   - Extension bridge for Chrome Web Store `.crx` installs.

5. **🐍 PYTHON (`tools/extension_engine.py`)**:
   - EasyList and uBlock Origin filter rule compiler.
   - Automated video/audio network media sniffer (HLS `.m3u8`, DASH `.mpd`, `.mp4`, `.wav`).

6. **💎 RUBY (`tools/theme_config.rb`)**:
   - Dynamic Liquid Glass shader preset generator (`cosmic_sapphire`, `quantum_oled`, `emerald_shield`).
   - CSS variables and JSON runtime preset exporter.

7. **⚛️ REACT + TYPESCRIPT + TAILWIND + FRAMER MOTION (`app/src/main/assets/web/`)**:
   - 100% Free-movable & resizable Super-Pill Address Bar (`mini`, `normal`, `wide`).
   - Helium Extensions Manager with 1-tap toggles.
   - Massive Settings Panel ("Radion Control Matrix").

---

## 💎 The Radion Super-Pill Address Bar

- **Pill-Shaped Liquid Glass Design**: Real optical backdrop blur (`backdrop-filter: blur(36px) saturate(210%)`), thin specular borders, and electric cyan glow (`#00E5FF`).
- **100% Free-Movable**: Drag anywhere on screen or snap to edges with spring physics.
- **Dynamically Resizable**:
  - **Ultra-Mini Mode**: Shrinks to a tiny 180px capsule, taking almost 0% screen space.
  - **Normal Pill Mode**: Clean 1-hand mobile pill with SSL lock and search input.
  - **Expanded Command Mode**: 96vw command bar showing Quickbangs (`!yt`, `!g`, `!gh`, `!w`, `!ddg`), Reader Mode, and extension shortcuts.

---

## 📦 Building with GitHub Actions

The repository is equipped with automated GitHub Actions CI/CD to build optimized TV and mobile APKs (< 50MB, ~3.4MB):
- **`Radion-arm64-v8a.apk`**: 64-bit Android phones, tablets, and 4K TVs.
- **`Radion-armeabi-v7a.apk`**: 32-bit Android TVs and legacy devices.
