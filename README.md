# DS4 Light v2.0 — No Root (Material 3 Jetpack Compose)

Android 12+ app for controlling a DualShock 4, DualSense, or DS4-mode controller (e.g. GameSir G8 Plus) RGB lightbar strictly through Android's public `InputDevice` / `LightsManager` APIs.

## No Root & Same Minimal Permissions
This project does **not** use root, `su`, shell commands, Shizuku, `sysfs`, USB Host permission, or internet access. The `AndroidManifest.xml` permissions remain unchanged from v1.0.

## Intentional `(1, 1, 1)` Minimum Brightness Floor
`Ds4ColorMath` enforces the intentional minimum RGB floor of `(1, 1, 1)` everywhere—in static colors, the brightness slider, HEX/RGB fine-tuning, presets, and every animated effect frame—so pure `(0, 0, 0)` is never sent to the controller lightbar.

## What's New in v2.0
- **Jetpack Compose Material 3 UI** with AMOLED Neon (default, inspired by `assets/icon.png`), Material You dynamic colors, System, and Light themes.
- **Interactive Controller Hero Card** with a custom `Canvas` silhouette whose lightbar glows and animates in real time, plus live connection, battery, and RGB readouts.
- **Dynamic Lighting Effects** running inside `Ds4LightService`:
  - Static (zero background animation timer)
  - Breathing (smooth fade between `(1, 1, 1)` and your color)
  - Rainbow Wave
  - Dual Pulse (smooth blend between two colors)
  - Pulse Flash (safe dim floor)
  - Battery Sync (color reflects real battery level & charging state)
- **Precision Controls**: Upgraded HSV color wheel, brightness slider with quick steps, HEX copy/input, RGB channel sliders, randomizer, and recent colors.
- **Saved Presets & Curated Gaming Profiles** stored locally in `SharedPreferences` (JSON, no extra dependencies).
- **Controller Diagnostics** showing connected devices, `VID:PID`, `hasRgbControl()`, battery details, and live RGB output.
- **Full English & Arabic Localization** with RTL support and live in-app language switching.
- **Upgraded Foreground Notification** with both **Refresh** and **Stop** actions.
- **Bug fixes**: UI now reads live service state directly instead of forgetting `serviceStarted` after app recreation; `Ds4LightService` preserves all original intent actions, static methods, and `SharedPreferences` keys.

## Build
Built with AGP 9.4.0 (built-in Kotlin 2.2.10), Compose Compiler plugin 2.2.10, Compose BOM `2025.12.00` (Material 3 `1.4.0`), Gradle 9.6.0, Java 17, `compileSdk 36`, and Build Tools `36.0.0`.
The included GitHub Actions workflow builds the debug APK automatically.

Original project by **you1mak**.
