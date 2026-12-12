#pragma once

#include "happy/core/HappyPackageReader.hpp"
#include "happy/core/HappyRuntime.hpp"
#include <map>
#include <string>
#include <vector>

namespace happy {

// Coordinates validated .happy packages and the in-memory runtime.
// This stage does not extract or execute native libraries.
class HappyModLoader {
public:
    explicit HappyModLoader(HappyRuntime& runtime);
    bool load_package(const std::string& package_file, const std::string& installed_game_version, std::string* error = nullptr);
    bool enable_mod(const std::string& id, std::string* error = nullptr);
    bool disable_mod(const std::string& id, std::string* error = nullptr);
    const HappyPackage* find_package(const std::string& id) const;
    std::vector<std::string> loaded_mods() const;
private:
    HappyRuntime& runtime_;
    std::map<std::string, HappyPackage> packages_;
};
} // namespace happy
