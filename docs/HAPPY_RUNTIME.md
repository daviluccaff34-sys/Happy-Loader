# Happy Runtime and Event System

## Overview

The Core now contains a small runtime state manager and a mandatory event bus. The event bus is part of the runtime API; mods and future app components should communicate through named events rather than depending on each other's internal implementation.

## Built-in events

| Event | Payload | Meaning |
|---|---|---|
| `mod.registered` | mod ID | Metadata was registered |
| `mod.enabled` | mod ID | Runtime state changed to enabled |
| `mod.disabled` | mod ID | Runtime state changed to disabled |

Event names are case-sensitive. Payloads are UTF-8 strings; the current built-in events send the mod ID.

## C++ example

```cpp
#include "happy/core/HappyRuntime.hpp"

happy::HappyRuntime runtime;

const auto subscription = runtime.events().subscribe(
    "mod.enabled",
    [](const std::string& event, const std::string& mod_id) {
        // React to the mod state change.
    }
);

// Later:
runtime.events().unsubscribe(subscription);
```

## Runtime state

`register_mod()` stores validated basic metadata. `enable_mod()` and `disable_mod()` change the in-memory state and emit the corresponding events. `enabled_mods()` returns the IDs currently marked enabled.

## Current boundary

This stage does not extract packages, load shared libraries, execute mod code, hook Geometry Dash, or provide game-specific callbacks. "Enabled" currently means enabled in the runtime's state registry only. The event bus is implemented in C++ and is not yet exposed through the C SDK ABI.

A future runtime integration stage must connect package installation and the SDK event API to this event bus, with explicit ABI and lifecycle guarantees.
