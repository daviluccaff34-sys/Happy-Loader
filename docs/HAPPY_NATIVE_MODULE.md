# Happy Native Module

HappyNativeModule is the native shared-library lifecycle layer for Happy mods.

## Lifecycle
1. Validate a .happy package.
2. Extract it into app-private internal storage using extract_happy_package().
3. Create a HappySdkBridge and keep it alive.
4. Pass the extracted library path and bridge.api() to HappyNativeModule::load().
5. The loader opens the library, requires happy_mod_init and happy_mod_shutdown, then calls init.
6. unload() calls shutdown before closing the library.

happy_mod_init() must return 0 for success. A non-zero result rejects the module. Failed initialization is closed without calling shutdown.

## Lifetime and trust rules
- HappyApi, HappySdkBridge, and HappyRuntime must remain alive until the module is unloaded.
- Unload modules before destroying the bridge/runtime.
- Native mods execute machine code with the host app's permissions. Only install and enable packages from sources you trust.
- Extract packages into the app's private internal directory. Do not load directly from untrusted or shared storage.
- This class does not inject code into Geometry Dash, locate game functions, or provide game-specific hooks.
- Dynamic loading is implemented for Android, Linux, and Apple platforms. Other platforms return an unsupported-platform error.

See core/include/happy/core/HappyNativeModule.hpp. CMake builds a small shared test module to check symbol lookup and init/unload lifecycle on supported host platforms. This does not prove compatibility with Geometry Dash or Android devices.
