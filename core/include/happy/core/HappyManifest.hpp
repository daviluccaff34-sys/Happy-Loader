#pragma once

#include <string>
#include <vector>

namespace happy {

struct HappyManifest {
    int format_version = 0;
    std::string id;
    std::string name;
    std::string version;
    std::string author;
    std::string description;
    std::vector<std::string> game_versions;
    std::string platform;
    std::vector<std::string> architectures;
    std::string library;
    std::vector<std::string> dependencies;
    std::string assets;
};

// Validates a decoded manifest against the paths found in the package and
// the installed game version. This function does not read ZIP files or JSON.
bool validate_manifest(
    const HappyManifest& manifest,
    const std::vector<std::string>& package_paths,
    const std::string& installed_game_version,
    std::string* error = nullptr
);

} // namespace happy
