# Happy Android Host and Game Bootstrap

## What this stage provides

The Android companion app and the game-side native bootstrap are separate
components. Android does not permit one ordinary app to load a native library
into another app's process. Therefore, installing Happy Loader by itself does
not integrate it into Geometry Dash.

This stage adds `happy_game_bootstrap`, a native shared library exposing a
small C ABI that must be loaded and called **inside the Geometry Dash process**
by a game-side integration component. It owns the Happy Runtime, SDK event
bridge, and native mod loader in the correct lifetime order.

## Game-side C ABI

Header: `sdk/include/happy/game_bootstrap.h`

The integration component running inside the game process must:

1. Package and load `libhappy_game_bootstrap.so` for ARM64.
2. Call `happy_game_bootstrap_start` with ABI version 1, the detected game
   version (for example `2.2091`), and a directory private to the game app.
3. Call `happy_game_bootstrap_load_package` for each installed `.happy`.
4. Call `happy_game_bootstrap_enable_mod` / `disable_mod` as requested.
5. Forward game lifecycle notifications with `happy_game_bootstrap_emit_event`.
6. Call `happy_game_bootstrap_stop` before unloading the library.

A successful call to this API starts the Happy engine in the current process.
It does not itself discover or hook Geometry Dash functions. Game-specific
callbacks and hook points must be implemented by a separate integration layer
for the exact game build.

## Important Android boundary

The companion app's `filesDir` is private to the companion app. The game-side
bootstrap must use storage private to the Geometry Dash package. The two apps
cannot directly share either private directory. A future installer/import
workflow must explicitly transfer `.happy` files through a user-approved
shared-storage or document-provider flow.

This repository does not yet contain a Geometry Dash APK patcher, a game
Activity modification, game-function hooks, or a verified in-game integration.
No code in this stage injects into another process or bypasses Android's app
sandbox. It creates the real native entrypoint that a separately packaged
game-side integration can call.

## Android host

The Android project is in `android/`, targets API 35, requires Android 8.0
(API 26) or newer, and currently configures ARM64 (`arm64-v8a`). The companion
host stores its own extracted packages under its private `filesDir/happy-mods`.

## Build

The root CMake project builds `happy_game_bootstrap` as a shared library and
includes a host test for its C ABI. The Android Gradle project reuses that root
CMake project. The first CMake configure downloads pinned miniz and
nlohmann/json dependencies, so network access is required.
