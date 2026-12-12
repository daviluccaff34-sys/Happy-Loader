# Happy Android Host

Stage 14 adds the first Android-facing host layer. It is a bridge to the existing
C++ Core, not yet a Geometry Dash integration or a finished launcher UI.

## Project

The Android Gradle project is in `android/`. It targets Android API 35,
requires Android 8.0 (API 26) or newer, and currently packages ARM64
(`arm64-v8a`) only.

The app's external CMake build reuses the repository root `CMakeLists.txt`.
The Android-only shared library target is `happy_android_host`.

## Kotlin entry point

Create a `HappyHost` with an Android `Context` and the installed game's
version string:

```kotlin
val happy = HappyHost(context, "2.2091")
happy.loadPackage(packageFile)
happy.enableMod("example.mod")
happy.disableMod("example.mod")
happy.close()
```

The host stores extracted mods under the app's private `filesDir/happy-mods`
directory. The native instance owns the objects in this lifetime order:
`HappyRuntime`, `HappySdkBridge`, then `HappyModLoader`. Destruction happens
in reverse order, so the loader shuts down modules before the bridge/runtime.

## Current boundary

- Package parsing, validation, extraction and native module lifecycle remain in
  the C++ Core.
- Kotlin exposes initialization, package loading, enabling and disabling.
- Only ARM64 is configured.
- There is no Activity, launcher screen, file picker, permissions UI, APK
  packaging for Geometry Dash, game injection, or in-game hook integration yet.
- The app-private directory is selected by the Android wrapper; the native
  extractor still relies on its caller to provide a private directory.

## Build

Open `android/` in Android Studio with Android SDK 35 and NDK installed, or
build it with Gradle after installing the Android command-line components.
The first CMake configure downloads the pinned miniz and nlohmann/json
dependencies, so network access is required.

This stage has been committed as source only. A successful Android build and
runtime test have not yet been confirmed.
