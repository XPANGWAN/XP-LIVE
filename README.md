# XP LIVE

A modern Android live streaming studio for console streaming and professional broadcasting.

## Project status

The project starts with a completely new native Android interface built using Kotlin and Jetpack Compose with Material Design 3.

### Current interface foundation

- Home dashboard and studio navigation
- Stream title and category controls
- Video source selection UI
- Custom RTMP destination placeholder
- Settings screen
- Dark graphite and silver visual system
- Vector Material icons
- GitHub Actions debug APK build

## Build

The Android debug APK is built automatically on pushes to `main` and can be downloaded from the **XP-LIVE-debug** artifact in GitHub Actions.

## Important

The streaming engine is intentionally not included yet. The first development stage focuses on designing and validating the new interface. The existing engine will be inspected and integrated only after the interface is approved.

## Android

- Package: `com.xplive.studio`
- Minimum SDK: 26
- Compile SDK: 35
- Kotlin + Jetpack Compose
- Material Design 3
