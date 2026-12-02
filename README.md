# Flashlight Tile

A lightweight Android Quick Settings tile that toggles the device flashlight through Android's official `CameraManager.setTorchMode()` API.

## Requirements

- Android 8.0 (API 26) or newer.
- A rear camera with flash.
- Camera permission granted to the app once before using the tile.

## Build

The project uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21, JDK 17, and Android SDK 35.

```bash
gradle assembleDebug
```

The APK is generated at:

```
app/build/outputs/apk/debug/app-debug.apk
```

GitHub Actions builds the debug APK on every push and pull request to `main`. Download it from the workflow run's Artifacts section.

## Install and add the tile

1. Install the debug APK.
2. Open **Flashlight Tile** and grant the camera permission.
3. Open Android Quick Settings and tap **Edit**.
4. Find **Flashlight** under available tiles and add it.
5. Tap the new tile to toggle the flashlight.

## Notes

- This app does not require root.
- The app does not access `/dev/flashlight` or write to kernel sysfs nodes.
- Camera permission is required by Android's public torch API.
- Some vendor ROMs may restrict third-party torch control. If HyperOS blocks the public API, the tile will report itself unavailable rather than modifying system permissions.
