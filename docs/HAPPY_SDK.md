# Happy SDK v1

The Happy SDK is the native C/C++ interface for independent Happy-Loader mods. It has no Geode dependency.

## Requirements
- Android NDK with CMake support
- CMake 3.16 or newer
- C++17
- Android ABI `arm64-v8a`

## Mod entry points
Each mod exports `happy_mod_init(const HappyApi*)` and `happy_mod_shutdown()`. Initialization returns 0 on success. The API provides logging and game-version lookup, plus an optional pointer to `HappyEventApi`. Check its pointer, structure size, version, and function pointers before calling it.

## Event API
The event system is mandatory in the Happy ecosystem. The SDK event table provides:
- `subscribe(event_name, callback, user_data)`: returns a subscription ID; zero indicates failure.
- `unsubscribe(subscription_id)`: cancels a subscription.
- `emit(event_name, payload)`: emits a named event with a UTF-8 string payload.

Callbacks receive the event name, payload, and the same opaque `user_data` pointer supplied at subscription. Callback strings are valid only for the duration of the call; copy them if they must be retained. Event names are case-sensitive. Empty names and null callbacks are invalid.

Unsubscribe during `happy_mod_shutdown()` so the runtime does not retain a callback into an unloaded library. The event API pointer and function pointers may be null when using an older or incomplete runtime.

The Core event bus already implements subscribe, unsubscribe, and emit in C++. This header defines the C ABI contract, but a runtime adapter connecting it to the Core event bus is still required. Mods therefore cannot receive events in Geometry Dash yet.

## Build the example
From the repository root, configure the example with an installed Android NDK:

```sh
cmake -S sdk/examples/hello_mod -B build-hello \
  -DCMAKE_TOOLCHAIN_FILE="$ANDROID_NDK/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI=arm64-v8a \
  -DANDROID_PLATFORM=android-24
cmake --build build-hello --config Release
```

The target writes `libhello_mod.so` into `sdk/examples/hello_mod/binaries/android/arm64-v8a/`.

Package it from the repository root:

```sh
python3 tools/happy_packager.py sdk/examples/hello_mod -o HappyHelloMod.happy
```

## Current API scope
SDK v1 defines logging, game-version lookup, and the event API contract. It does not provide game hooks, gameplay helpers, UI APIs, or object access.

The header and example define an interface; they do not mean a working loader/runtime already exists. The current Core can inspect packages and maintain metadata/state, but does not load or execute mod libraries. Runtime integration and device testing remain future work.
