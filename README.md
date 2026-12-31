# AERO SO2 Toolkit — Android demo

This is a standalone Kotlin Android app containing:
- an ESP-style **visualizer with simulated targets**;
- a local skin catalog with color previews.

It does **not** connect to Standoff 2, inspect its process, read game memory,
modify network traffic, unlock inventory, or apply skins in the game.

## Requirements
- Android Studio with JDK 17
- Android Gradle Plugin 8.7.3
- Kotlin Android plugin 2.0.21
- Gradle 8.9 (use Android Studio's Gradle wrapper generation/sync)
- Android SDK Platform 35

## Build
Open this folder in Android Studio, let Gradle sync, then run the `app` configuration.

Command line, from this directory, with Gradle 8.9 installed:
```bash
gradle assembleDebug
```

Expected output:
`app/build/outputs/apk/debug/app-debug.apk`

Build was not run in the file-generation environment because an Android SDK/Gradle
toolchain is not provided there.
