#pragma once

#include "happy/core/ModInfo.hpp"

#include <map>
#include <string>
#include <string_view>
#include <vector>

namespace happy {

class ModRegistry {
public:
    // Adds metadata for a mod. IDs must be unique and use lowercase
    // letters, digits, dots, underscores, or hyphens.
    // Returns false and optionally explains why when the entry is invalid.
    bool add(ModInfo info, std::string* error = nullptr);

    // Returns nullptr when the ID is not registered.
    const ModInfo* find(std::string_view id) const;

    // Returns a copy of all registered metadata, ordered by ID.
    std::vector<ModInfo> list() const;

    std::size_t size() const noexcept;

private:
    std::map<std::string, ModInfo, std::less<>> mods_;
};

} // namespace happy
