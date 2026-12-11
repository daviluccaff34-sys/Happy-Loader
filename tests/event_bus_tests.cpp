#include "happy/core/HappyEventBus.hpp"

#include <cassert>
#include <string>

int main() {
    happy::HappyEventBus bus;
    int calls = 0;
    const auto id = bus.subscribe("test.event",
        [&calls](const std::string& name, const std::string& payload) {
            assert(name == "test.event");
            assert(payload == "hello");
            ++calls;
        });

    assert(id != 0);
    assert(bus.subscriber_count("test.event") == 1);
    assert(bus.emit("test.event", "hello") == 1);
    assert(calls == 1);
    assert(bus.unsubscribe(id));
    assert(!bus.unsubscribe(id));
    assert(bus.emit("test.event", "hello") == 0);
    assert(calls == 1);

    bus.subscribe("test.event", [](const std::string&, const std::string&) {
        throw 42;
    });
    int later_listener = 0;
    bus.subscribe("test.event", [&later_listener](const std::string&, const std::string&) {
        ++later_listener;
    });
    bus.emit("test.event");
    assert(later_listener == 1);
    assert(bus.subscribe("", [](const std::string&, const std::string&) {}) == 0);
    return 0;
}
