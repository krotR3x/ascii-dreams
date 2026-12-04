# Contributing to ASCII Dreams

Thank you for your interest in contributing to **ASCII Dreams**!

## Ways to Contribute

- **New ASCII Animations**: Add procedural 3D, cellular, or sprite-based animations in `:engine`.
- **Color Presets & Character Ramps**: Propose new terminal palettes or ramp styles.
- **Performance Improvements**: Optimize grid rendering, math approximations, or battery efficiency.
- **Bug Fixes & UI Polish**: Improve Jetpack Compose screens, accessibility, or tablet/foldable layouts.

## Adding a New Built-in Animation

1. Implement `AsciiAnimation` in `engine/src/main/java/com/asciidreams/engine/animations/`.
2. Define a unique `AnimationMetadata` (`id`, `name`, `description`, `category`, `tags`).
3. Render cleanly using `AsciiGrid` (`setCell`, `setDepthCell`, `drawText`, `drawSprite`, `drawLine`) while respecting:
   - `context.cellAspect` so shapes are not stretched vertically.
   - `effectiveTime(timeSeconds, config)` and `effectiveRotation(timeSeconds, config)`.
   - `gridCenter(grid, config, context)` and `baseVisualRadius(grid, config, context)`.
   - `config.effectiveRamp()`, `config.intensity`, and `config.objectSize`.
4. Register your animation factory in `AnimationRegistry.builtInFactories`.
5. Run unit tests to verify every animation renders non-empty frames:
   ```bash
   ./gradlew testDebugUnitTest
   ```

## Code Style

- Follow standard Kotlin formatting (`kotlin.code.style=official`).
- Avoid per-frame heap allocations inside `AsciiAnimation.render(...)`.
- Keep `:engine` decoupled from Android UI/Compose dependencies.
- Submit focused pull requests with a clear description and screenshots if UI changes are involved.
