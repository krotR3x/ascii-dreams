# ASCII Dreams

> Turn your Android home screen into a living, breathing retro terminal universe.

**ASCII Dreams** is a free, open-source Android Live Wallpaper application built with **Kotlin**, **Jetpack Compose**, and a custom zero-allocation **Android Canvas ASCII rendering engine**. It includes 30 real-time procedural ASCII animations, deep visual customization, 7 curated CRT/terminal presets, and a built-in Custom ASCII Frame Creator.

---

## Features

### 30 Built-in Live ASCII Animations

| Category | Animations |
| :--- | :--- |
| **Basic Objects (1–10)** | **ASCII Donut** (3D shaded torus), **Floating Ball**, **Planet**, **Saturn** (3D z-buffered rings), **Cube** (3D wireframe), **Heart**, **Star**, **Moon** (live lunar phases), **Fish**, **Ghost** |
| **Advanced Scenes (11–20)** | **Matrix Rain**, **Space** (3D starfield warp), **Aquarium**, **Fire** (cellular heat simulation), **Waves**, **Galaxy** (spiral arms), **Black Hole** (accretion disk), **DNA** (3D double helix), **Clouds**, **Mountain** (parallax nightscape) |
| **Creative Ideas (21–30)** | **Retro Computer**, **Cat**, **UFO**, **Rocket**, **Coffee**, **Clock** (live system time), **Aquarium Window**, **Digital Rain Face**, **Floating Islands**, **Particle Universe** (morphing 3D attractors) |

### Customization & Presets

- **Visual Controls**: Character density, font size, brightness, animation intensity, object size, horizontal & vertical offset.
- **Motion Controls**: Animation speed, rotation speed, FPS limit (`10–60 FPS`), and direction (`Forward`, `Reverse`, `Ping-Pong`).
- **Character Ramps**: `Standard`, `Detailed`, `Blocks`, `Binary`, `Matrix`, `Minimal`, `Dots`, or any custom character ramp.
- **Color Picker**: Full RGB/Hex picker + swatches for background, foreground, and accent/glow colors with optional dual-tone gradients.
- **7 Built-in Presets**:
  - `Terminal Green`
  - `Amber CRT`
  - `Pure White`
  - `Cyberpunk`
  - `Midnight Blue`
  - `Monochrome`
  - `Vaporwave`

### Custom ASCII Creator

- Monospace ASCII art editor with quick-insert character palette.
- Multi-frame timeline (`Add`, `Duplicate`, `Delete`, adjustable frame duration in ms).
- Procedural motion overlays (`Static/Frame-based`, `Pulse`, `Float`, `Wave`, `Digital Shimmer`).
- Import & export configurations and custom creations as portable **JSON**.

### Battery & Performance Optimization

- Real Android `WallpaperService` running on a dedicated background `HandlerThread`.
- Automatically pauses rendering when the home screen is covered or the screen turns off (`onVisibilityChanged`).
- Automatic FPS throttling when Android Battery Saver mode is active.
- Run-length batched `Canvas.drawText` rendering with pre-allocated `Paint` shade buckets and reusable primitive buffers.

---

## Screenshots

```text
+-------------------------------+   +-------------------------------+
| > ASCII_DREAMS   [WALLPAPER]  |   | > GALLERY          [+ Custom] |
| +---------------------------+ |   | [ Search animations, tags... ]|
| |       _..---.._           | |   | [All (30)] [Basic] [Advanced] |
| |    .-~  :::::  ~-.        | |   | +------------+ +------------+ |
| |   /   ::     ::   \       | |   | |   @@@@@    | | 0 1 A $ #  | |
| |   |  ::       ::  |       | |   | |  @     @   | | 1 0 F * 9  | |
| |    \  ':::::::'  /        | |   | |   @@@@@    | | 9 A 2 + 1  | |
| |     '~.._____..~'         | |   | | ASCII Donut| | Matrix Rain| |
| +---------------------------+ |   | +------------+ +------------+ |
| [ Set Wallpaper ] [Customize] |   | +------------+ +------------+ |
+-------------------------------+   +-------------------------------+
```

> **Note**: Add PNG captures under `docs/screenshots/` when publishing release screenshots on GitHub.

---

## Installation (APK)

1. Download `app-debug.apk` (or build it from source below).
2. Transfer the APK to your Android phone (Android 7.0+ / API 24+) and allow installation from unknown sources if prompted.
3. Open **ASCII Dreams**, pick any animation or customize colors/speed, and tap **Set Wallpaper**.
4. Confirm in Android's system Live Wallpaper preview screen by tapping **Set wallpaper** → **Home screen** (or **Home screen and lock screen**).

---

## Build Instructions

### Prerequisites

- **JDK 17**
- **Android SDK** (Platform API 35, Build-Tools 35.0.0)
- **Android Studio** (Ladybug or newer) or CLI via Gradle Wrapper

### Build via Command Line

```bash
git clone https://github.com/your-username/ascii-dreams.git
cd ascii-dreams

# Run engine unit tests (verifies all 30 animations & JSON serialization)
./gradlew testDebugUnitTest

# Build installable debug APK
./gradlew assembleDebug
```

The APK will be generated at:
`app/build/outputs/apk/debug/app-debug.apk`

To install directly onto a connected phone via ADB:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Build via Android Studio

1. Open the `ascii-dreams` root folder in Android Studio.
2. Allow Gradle sync to finish.
3. Select the `app` run configuration and click **Run** or **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

---

## Architecture

See [ARCHITECTURE.md](ARCHITECTURE.md) for a detailed breakdown of the `:engine` and `:app` modules, grid rendering pipeline, and live wallpaper lifecycle management.

---

## Roadmap

- [ ] Interactive touch ripple response on the home screen wallpaper
- [ ] Optional audio-reactive ASCII mode (microphone permission opt-in)
- [ ] Per-wallpaper scheduled scene rotation (day/night ASCII switching)
- [ ] Community ASCII art pack browser (offline JSON bundles)
- [ ] F-Droid reproducible release build metadata

---

## Contributing

Contributions are welcome! Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request.

## License

Released under the [MIT License](LICENSE).
