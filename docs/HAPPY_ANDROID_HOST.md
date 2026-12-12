# Happy Android Host and Game Bootstrap

## Current Android game-host implementation

The Android GeometryDashActivity is now an in-process game host, not an external launcher or placeholder screen.

It is designed for the installed Play Store package:

- Package: com.robtopx.geometryjump
- Android version name: 2.2.145
- Android version code: 42
- Geometry Dash target label: 2.2091
- ABI: arm64-v8a

The Activity reads the installed package metadata, adds the game's APK/split assets to its AssetManager, loads the C++ runtime and the game's FMOD/Cocos native libraries, initializes the Cocos JNI bridge and creates an OpenGL ES 2 surface. The Happy native host is started in the same app process before the Cocos renderer begins its first frame. Installed .happy packages are loaded from the companion app's private package directory and enabled IDs are restored from preferences.

Happy-owned Java bridge classes are under org.cocos2dx.lib, org.fmod, and com.customRobTop. They provide Android JNI entry points expected by the target game's native libraries; Happy does not use Geode as a runtime dependency.

## Native mod bootstrap

Header: sdk/include/happy/game_bootstrap.h

The game-side bootstrap API exposes:

- happy_game_bootstrap_start
- happy_game_bootstrap_stop
- happy_game_bootstrap_load_package
- happy_game_bootstrap_enable_mod
- happy_game_bootstrap_disable_mod
- happy_game_bootstrap_emit_event

The Android host currently uses the Happy JNI host, which owns the runtime, SDK bridge, and mod loader inside the Activity process. Package activation invokes each mod's happy_mod_init entry point; deactivation invokes happy_mod_shutdown.

## Important verification boundary

The Android CI can verify Kotlin compilation, native compilation, and host tests. It cannot prove that the proprietary Play Store game binary successfully starts on a specific device. A real device run is still required to validate Android linker namespace behavior, JNI symbol compatibility, FMOD startup, the game's data/save path, and actual rendering on Geometry Dash 2.2091.

The Happy SDK currently provides package lifecycle and event callbacks. Game-specific gameplay hooks, object/render hooks, and a compatibility-tested hook API are not yet implemented. Therefore a mod can be loaded and initialized by Happy, but a mod requiring game hooks cannot be assumed to alter gameplay until those APIs exist.

No code injects into a separate process or bypasses Android's app sandbox. The game is hosted in the Happy Activity's own process using the installed package's readable APK assets and native libraries.

## Build

The Android project is in android/, targets API 35, requires Android 8.0 (API 26) or newer, and currently configures ARM64 (arm64-v8a). The root CMake project builds happy_game_bootstrap as a shared library and includes a host test for its C ABI. The first CMake configure downloads pinned miniz and nlohmann/json dependencies, so network access is required.
