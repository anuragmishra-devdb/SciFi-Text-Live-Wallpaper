# SciFi Text Live Wallpaper

SciFi Text Live Wallpaper is an Android application written in Java that lets users turn custom text into a futuristic live wallpaper. The app includes a configurable editor screen, a real-time animated preview, and a live wallpaper service powered by the same Canvas renderer used in the preview.

## Features

- Enter custom text and preview it instantly
- Choose text color, background gradient, animation style, and sci-fi font
- Enable or disable matrix rain and particle field effects
- Save presets for quick reuse
- Generate random sci-fi signal text
- Launch the system live wallpaper picker to apply the wallpaper
- Persist settings so the wallpaper updates in real time after changes

## Implemented Sci-Fi Effects

- Neon glow text rendering
- Hologram-style flicker
- Matrix-style scrolling character rain
- Animated particle background
- Scanline overlay
- Text animations: Scroll, Blink, Typing

## Tech Stack

- Language: Java
- UI: Material Design 3 components with View Binding
- Rendering: Android Canvas API
- Wallpaper: `WallpaperService` and custom `Engine`
- Persistence: `SharedPreferences`
- Minimum SDK: 24
- Target SDK: 34
- Compile SDK: 34
- Java compatibility: 17

## Project Structure

```text
app/src/main/java/com/scifi/textwallpaper/
|- MainActivity.java
|- data/
|  |- WallpaperConfig.java
|  |- WallpaperOptionCatalog.java
|- render/
|  |- SciFiTextRenderer.java
|- ui/
|  |- WallpaperPreviewView.java
|- util/
|  |- PresetStorage.java
|  |- SciFiTextGenerator.java
|  |- WallpaperPreferences.java
|- wallpaper/
|  |- SciFiWallpaperService.java
```

## Key Components

### `MainActivity`

Provides the editor UI where the user can:

- Enter custom wallpaper text
- Select color, background, animation, and font options
- Save presets
- Generate random text
- Open the live wallpaper picker

### `WallpaperPreviewView`

Displays an animated preview inside the app and reuses the same renderer as the live wallpaper for visual consistency.

### `SciFiTextRenderer`

Handles all visual rendering and animation logic, including:

- background gradients and grid
- neon text glow
- matrix rain
- particles
- scanlines
- scrolling, blinking, and typing animations

### `SciFiWallpaperService`

Implements the Android live wallpaper engine, renders frames efficiently, and pauses drawing when the wallpaper is not visible or the screen is off.

## Permissions

The app declares the following permissions in `AndroidManifest.xml`:

- `android.permission.SET_WALLPAPER`
- `android.permission.SET_WALLPAPER_HINTS`

The wallpaper service also uses:

- `android.permission.BIND_WALLPAPER` on the service declaration

Note: live wallpaper placement behavior, including home screen and lock screen selection when supported, is controlled by the system live wallpaper picker on the device.

## Build Requirements

To build the project in Android Studio, make sure you have:

- Android Studio Iguana or newer
- Android SDK Platform 34
- JDK 17

This project includes the Gradle wrapper, so a separate Gradle installation is not required.

## Open In Android Studio

1. Open Android Studio.
2. Choose **Open**.
3. Select the project folder:

```text
C:\data\live wallpaper
```

4. Let Android Studio sync the Gradle files.
5. Run the app on a physical device or emulator.

## Build From Command Line

From the project root:

```powershell
.\gradlew.bat assembleDebug
```

Generated APK:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Current verified debug APK:

```text
C:\data\live wallpaper\app\build\outputs\apk\debug\app-debug.apk
```

## How To Use

1. Launch the app.
2. Enter the text you want to display.
3. Choose the text color, background, animation, and font.
4. Toggle matrix rain or particle effects if desired.
5. Tap **Preview** to confirm the live result.
6. Tap **Set as Live Wallpaper**.
7. In the system wallpaper picker, choose where to apply it if your device supports those options.

## Presets And Live Updates

- Presets are stored locally using `SharedPreferences`
- The wallpaper engine listens for preference changes
- Any saved configuration is immediately available to the live wallpaper service

## Design Notes

- The app uses a dark futuristic interface with bundled sci-fi fonts
- Rendering is done with Canvas for a lightweight, battery-conscious implementation
- Animation pauses when the wallpaper is not visible or the screen is off

## Verified Build Status

The project was built successfully with:

```powershell
.\gradlew.bat assembleDebug
```

Debug APK output:

```text
C:\data\live wallpaper\app\build\outputs\apk\debug\app-debug.apk
```

## Optional Future Enhancements

These ideas are not currently implemented, but the project is structured to make them straightforward to add:

- release signing configuration
- custom color picker dialogs instead of preset dropdowns
- wallpaper-specific settings activity
- ambient background audio toggle
- OpenGL renderer for more advanced visual effects

## License

This project does not currently include a license file. Add one if you plan to distribute or publish the code.
