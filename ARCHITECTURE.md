# Architecture Documentation

ASCII Dreams is structured as a modular two-module Android Gradle project that strictly separates the rendering engine from the Android UI and live wallpaper host.

## Modules

```text
ascii-dreams/
├── engine/                 # Pure ASCII rendering & procedural animation library
│   ├── model/              # AnimationConfig, AsciiPreset, CharacterSet, CustomAnimation
│   ├── core/               # AsciiGrid, AsciiRenderer, AnimationRegistry, MathUtils
│   └── animations/         # 30 built-in animations + CustomAsciiAnimation
└── app/                    # Android application, Live Wallpaper service & Compose UI
    ├── data/               # PreferencesRepository (SharedPreferences + StateFlow)
    ├── wallpaper/          # AsciiWallpaperService & WallpaperHelper
    └── ui/                 # Jetpack Compose screens, theme & Canvas preview surface
```

## Rendering Pipeline

1. **Grid Allocation & Reuse (`AsciiGrid`)**
   - `AsciiGrid` holds reusable primitive buffers: `chars: CharArray`, `intensities: FloatArray`, `accents: FloatArray`, and `zBuffer: FloatArray`.
   - Grid dimensions (`cols × rows`) adapt automatically to screen resolution, orientation, font size, and character density.

2. **Procedural & Frame Animation (`AsciiAnimation`)**
   - Each animation implements `render(grid, timeSeconds, config, context)`.
   - `RenderContext` supplies `cellAspect` (glyph height-to-width ratio so 3D spheres and toruses preserve circular proportions), `parallaxX` (home screen swipe offset), and `currentTimeMillis` (for live time animations like `Clock`).

3. **Run-Batched Canvas Drawing (`AsciiRenderer`)**
   - Pre-allocates a `3 × 10` matrix of `Paint` objects (3 accent blend levels × 10 brightness levels).
   - Groups contiguous horizontal ASCII characters sharing the same `(accentBucket, shadeBucket)` into single `Canvas.drawText(char[], offset, count, x, y, paint)` calls.
   - Non-ASCII glyphs (such as block shading `░▒▓█` or dot symbols) are drawn individually at exact grid coordinates so system fallback font metrics never misalign neighboring columns.
   - Zero `String` objects are allocated per frame during rendering.

## Live Wallpaper Lifecycle (`AsciiWallpaperService`)

- Runs on a dedicated `HandlerThread` (`AsciiWallpaperEngine`) to avoid blocking the main UI thread.
- Subscribes to `PreferencesRepository` flows (`configFlow`, `customAnimationsFlow`, `settingsFlow`) so customizations apply immediately to an active wallpaper.
- **Battery Optimization**:
  - `onVisibilityChanged(false)` immediately cancels scheduled frame callbacks, consuming zero CPU when the screen is off or covered by an app.
  - Checks `PowerManager.isPowerSaveMode` and throttles frame rate to ≤15 FPS when Battery Saver Auto-Throttle is enabled.
- **Screen Rotation & Aspect Ratios**:
  - `onSurfaceChanged` updates surface bounds and recomputes grid columns/rows dynamically on the next frame.
