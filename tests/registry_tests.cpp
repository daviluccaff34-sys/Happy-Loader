#include "happy/core/ModRegistry.hpp"

#include <cassert>
#include <iostream>
#include <string>

int main() {
    happy::ModRegistry registry;
    std::string error;

    happy::ModInfo first{
        "happy.example",
        "Example Mod",
        "1.0.0",
        "Happy Team",
        "A test entry for the registry."
    };

    assert(registry.add(first, &error));
    assert(error.empty());
    assert(registry.size() == 1);

    const happy::ModInfo* found = registry.find("happy.example");
    assert(found != nullptr);
    assert(found->name == "Example Mod");
    assert(found->version == "1.0.0");

    assert(registry.find("missing.mod") == nullptr);

    // Duplicate IDs must be rejected.
    assert(!registry.add(first, &error));
    assert(!error.empty());
    assert(registry.size() == 1);

    // IDs with uppercase letters or spaces are rejected.
    happy::ModInfo invalid{
        "Happy Mod",
        "Invalid Mod",
        "1.0",
        "Tester",
        ""
    };
    assert(!registry.add(invalid, &error));

    // Required metadata cannot be blank.
    happy::ModInfo missing_name{
        "happy.no-name",
        "",
        "1.0",
        "Tester",
        ""
    };
    assert(!registry.add(missing_name, &error));

    const auto all = registry.list();
    assert(all.size() == 1);
    assert(all.front().id == "happy.example");

    std::cout << "All Happy-Loader Core registry tests passed.\n";
    return 0;
}
