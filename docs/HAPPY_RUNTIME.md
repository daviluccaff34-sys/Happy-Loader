# Happy Runtime and Event System

## Overview
The Core contains a runtime state manager and a mandatory event bus. Components communicate through named events rather than depending on each other's internal implementation.

## Built-in events
| Event | Payload | Meaning |
|---|---|---|
| `mod.registered` | mod ID | Metadata was registered |
| `mod.enabled` | mod ID | Runtime state changed to enabled |
| `mod.disabled` | mod ID | Runtime state changed to disabled |

Event names are case-sensitive. Payloads are UTF-8 strings; built-in events send the mod ID.

## C++ example
```cpp
#include "happy/core/HappyRuntime.hpp"
happy::HappyRuntime runtime;
const auto subscription = runtime.events().subscribe(
    "mod.enabled",
    [](const std::string& event, const std::string& mod_id) {
        // React to the state change.
    }
);
runtime.events().unsubscribe(subscription);
```

## SDK event API
The C ABI contract is declared in `sdk/include/happy/sdk.h`:
- `HappyEventApi.subscribe` subscribes a mod callback and returns an ID.
- `HappyEventApi.unsubscribe` cancels that subscription.
- `HappyEventApi.emit` publishes a named event and UTF-8 payload.
- Callbacks receive event name, payload, and caller-provided `user_data`.

The SDK example subscribes to `mod.enabled` and removes its subscription during shutdown. See [docs/HAPPY_SDK.md](HAPPY_SDK.md).

## Runtime state
`register_mod()` stores basic metadata. `enable_mod()` and `disable_mod()` change in-memory state and emit the corresponding events. `enabled_mods()` returns IDs currently marked enabled.

## Current boundary
The C++ event bus is implemented and the SDK C ABI contract is now defined. A runtime adapter still needs to populate `HappyApi.events` with functions backed by that event bus. Until that adapter and the native loader exist, a compiled mod cannot subscribe to events in Geometry Dash.

This stage does not extract packages, load shared libraries, execute mod code, hook Geometry Dash, or provide game-specific callbacks. "Enabled" currently means enabled in the runtime's state registry only.
