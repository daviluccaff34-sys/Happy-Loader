# Happy SDK v1

The Happy SDK is the native C/C++ interface for independent Happy-Loader mods. It has no Geode dependency.

## Requirements

- Android NDK with CMake support
- CMake 3.16 or newer
- C++17
- Android ABI `arm64-v8a`

## Mod entry points

Each mod exports two C ABI functions:

- `happy_mod_init(const HappyApi*)`: called by a future Happy-Loader runtime during initialization. Return 0 on success.
- `happy_mod_shutdown()`: called when the runtime disables or unloads the mod.

The `HappyApi` structure currently provides `log(level, message)` and `get_game_version()`. It also includes a structure size and ABI version for compatibility checks.

## Build the example

From the repository root, configure the example using an installed Android NDK:

```sh
cmake -S sdk/examples/hello_mod -B build-hello \
  -DCMAKE_TOOLCHAIN_FILE="$ANDROID_NDK/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI=arm64-v8a \
  -DANDROID_PLATFORM=android-24
cmake --build build-hello --config Release
```

The CMake target writes `libhello_mod.so` into `sdk/examples/hello_mod/binaries/android/arm64-v8a/`.

Package the example from the repository root:

```sh
python3 tools/happy_packager.py sdk/examples/hello_mod -o HappyHelloMod.happy
```

## Current API scope

SDK v1 exposes only logging and game-version information. It does not yet provide game hooks, gameplay helpers, UI APIs, or object access. Those APIs require a documented runtime contract and compatibility testing.

The SDK header and example define an interface; they do not mean a working loader/runtime already exists. The current Core can inspect packages but does not load or execute their libraries. Runtime integration and device testing remain future work.
