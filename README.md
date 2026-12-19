# DS4 Light — No Root (Material 3 Jetpack Compose)

Android 12+ app for controlling a DualShock 4, DualSense, or DS4-mode controller (e.g. GameSir G8 Plus) RGB lightbar strictly through Android's public `InputDevice` / `LightsManager` APIs.

## No Root & Same Minimal Permissions
This project does **not** use root, `su`, shell commands, Shizuku, `sysfs`, USB Host permission, or internet access. The `AndroidManifest.xml` permissions remain unchanged.

## Features
- **Jetpack Compose Material 3 UI** with AMOLED Neon (default), Material You dynamic colors, System, and Light themes.
- **Floating Futuristic Bottom Navigation Bar** with full customization from Settings (size, position, color, corner radius, borders, labels, or automatic default).
- **Interactive Controller Hero Card** with a custom `Canvas` silhouette whose lightbar glows and animates in real time, plus live connection, battery, and RGB readouts.
- **Dynamic Lighting Effects** running inside `Ds4LightService`:
  - Static (zero background animation timer)
  - Breathing
  - Rainbow Wave
  - Dual Pulse (smooth blend between two colors)
  - Pulse Flash
  - Battery Sync (color reflects real battery level & charging state)
- **Precision Controls**: HSV color wheel, brightness slider with quick steps, HEX copy/input, RGB channel sliders, randomizer, and recent colors.
- **Saved Presets & Curated Gaming Profiles** stored locally in `SharedPreferences` (JSON, no extra dependencies).
- **Controller Diagnostics** showing connected devices, `VID:PID`, `hasRgbControl()`, battery details, and live RGB output.
- **Full English & Arabic Localization** with RTL support and live in-app language switching.
- **Adaptive Launcher Icon & Monochrome Notification Icon** with both **Refresh** and **Stop** actions.

## Build
Built with AGP 9.4.0 (built-in Kotlin 2.2.10), Compose Compiler plugin 2.2.10, Compose BOM `2025.12.00` (Material 3 `1.4.0`), Gradle 9.6.0, Java 17, `compileSdk 36`, and Build Tools `36.0.0`.
The included GitHub Actions workflow builds a minified, resource-shrunk release APK (R8 enabled) with a consistent signing key so future updates install cleanly over previous versions.

Original project by **you1mak**.
