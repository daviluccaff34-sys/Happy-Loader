# Happy SDK Runtime Bridge

## Purpose
HappySdkBridge connects the SDK C event table to the Core HappyEventBus. A host can pass its HappyApi table to a future native module host.

## Host usage

```cpp
#include "happy/core/HappySdkBridge.hpp"
happy::HappyRuntime runtime;
happy::HappySdkBridge bridge(runtime, host_log, host_game_version);
const HappyApi* mod_api = bridge.api();
// A future native module host passes mod_api to happy_mod_init().
```

The bridge implements subscribe, unsubscribe, and emit. Subscribe returns the Core subscription ID. Unsubscribe returns 0 on success and -1 when invalid or missing. Emit returns 0 for valid input and -1 for invalid input. A null payload becomes an empty string.

## Lifetime and constraints
Keep the bridge, runtime, and host callbacks alive until initialized mods have unsubscribed and shut down. The current SDK callbacks have no runtime context, so this implementation supports one active Happy runtime per process. Multi-runtime routing needs a later ABI revision. The bridge destructor clears the active bridge pointer when it owns it.

The bridge is not a module loader. It does not open .happy packages, extract or map .so libraries, call mod entry points, inject into Geometry Dash, or provide gameplay hooks.
