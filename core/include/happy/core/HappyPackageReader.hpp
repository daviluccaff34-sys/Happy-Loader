#pragma once

#include "happy/core/HappyManifest.hpp"

#include <string>
#include <vector>

namespace happy {

struct HappyPackage {
    HappyManifest manifest;
    std::string file_path;
    std::vector<std::string> files;
};

// Opens a .happy ZIP package, parses its root manifest.json, and validates it.
// This function only inspects the package; it does not extract or execute code.
bool open_happy_package(
    const std::string& package_file,
    const std::string& installed_game_version,
    HappyPackage* output,
    std::string* error = nullptr
);

} // namespace happy
