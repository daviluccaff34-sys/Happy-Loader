#include "happy/core/HappyRuntime.hpp"

#include <cassert>
#include <string>

int main() {
    happy::HappyRuntime runtime;
    int enabled_events = 0;
    runtime.events().subscribe("mod.enabled",
        [&enabled_events](const std::string&, const std::string& id) {
            assert(id == "example.hello");
            ++enabled_events;
        });

    happy::ModInfo info;
    info.id = "example.hello";
    info.name = "Hello";
    info.version = "1.0.0";

    std::string error;
    assert(runtime.register_mod(info, &error));
    assert(error.empty());
    assert(runtime.mod_count() == 1);
    assert(runtime.find_mod("example.hello") != nullptr);
    assert(!runtime.is_enabled("example.hello"));

    assert(runtime.enable_mod("example.hello", &error));
    assert(runtime.is_enabled("example.hello"));
    assert(enabled_events == 1);
    assert(!runtime.enable_mod("example.hello", &error));

    assert(runtime.disable_mod("example.hello", &error));
    assert(!runtime.is_enabled("example.hello"));
    assert(runtime.enabled_mods().empty());
    assert(!runtime.disable_mod("missing", &error));
    return 0;
}
