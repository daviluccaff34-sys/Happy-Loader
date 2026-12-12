#include "happy/core/HappyModLoader.hpp"
#include <utility>

namespace happy {
namespace {
void set_error(std::string* error, const std::string& message) { if (error) *error = message; }
}
HappyModLoader::HappyModLoader(HappyRuntime& runtime) : runtime_(runtime) {}

bool HappyModLoader::load_package(const std::string& package_file, const std::string& installed_game_version, std::string* error) {
    HappyPackage package;
    if (!open_happy_package(package_file, installed_game_version, &package, error)) return false;
    const std::string id = package.manifest.id;
    if (packages_.find(id) != packages_.end() || runtime_.find_mod(id) != nullptr) {
        set_error(error, "A package with this mod ID is already loaded or registered.");
        return false;
    }
    ModInfo info;
    info.id = package.manifest.id;
    info.name = package.manifest.name;
    info.version = package.manifest.version;
    info.author = package.manifest.author;
    info.description = package.manifest.description;
    if (!runtime_.register_mod(std::move(info), error)) return false;
    packages_.emplace(id, std::move(package));
    if (error) error->clear();
    return true;
}

bool HappyModLoader::enable_mod(const std::string& id, std::string* error) {
    const auto package = packages_.find(id);
    if (package == packages_.end()) { set_error(error, "The mod package is not loaded by HappyModLoader."); return false; }
    for (const auto& dependency : package->second.manifest.dependencies) {
        if (packages_.find(dependency) == packages_.end() || !runtime_.is_enabled(dependency)) {
            set_error(error, "A required dependency is missing or disabled: " + dependency);
            return false;
        }
    }
    return runtime_.enable_mod(id, error);
}

bool HappyModLoader::disable_mod(const std::string& id, std::string* error) {
    if (packages_.find(id) == packages_.end()) { set_error(error, "The mod package is not loaded by HappyModLoader."); return false; }
    for (const auto& item : packages_) {
        if (item.first == id || !runtime_.is_enabled(item.first)) continue;
        for (const auto& dependency : item.second.manifest.dependencies) {
            if (dependency == id) { set_error(error, "Another enabled mod depends on this mod: " + item.first); return false; }
        }
    }
    return runtime_.disable_mod(id, error);
}

const HappyPackage* HappyModLoader::find_package(const std::string& id) const {
    const auto found = packages_.find(id);
    return found == packages_.end() ? nullptr : &found->second;
}
std::vector<std::string> HappyModLoader::loaded_mods() const {
    std::vector<std::string> result;
    result.reserve(packages_.size());
    for (const auto& item : packages_) result.push_back(item.first);
    return result;
}
} // namespace happy
