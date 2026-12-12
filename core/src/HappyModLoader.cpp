#include "happy/core/HappyModLoader.hpp"
#include "happy/core/HappyPackageExtractor.hpp"

#include <filesystem>
#include <utility>

namespace happy {
namespace fs = std::filesystem;
namespace {
void set_error(std::string* error, const std::string& message) { if (error) *error = message; }
}

HappyModLoader::HappyModLoader(HappyRuntime& runtime) : runtime_(runtime) {}

HappyModLoader::HappyModLoader(HappyRuntime& runtime, HappySdkBridge& bridge, std::string private_mods_directory)
    : runtime_(runtime), bridge_(&bridge), private_mods_directory_(std::move(private_mods_directory)) {}

HappyModLoader::~HappyModLoader() {
    // Publish shutdown state while modules are still resident, then let their
    // destructors call happy_mod_shutdown() before dlclose().
    // The caller must keep the bridge/runtime alive until this loader is destroyed.
    for (const auto& item : native_modules_) {
        if (runtime_.is_enabled(item.first)) runtime_.disable_mod(item.first, nullptr);
    }
    native_modules_.clear();
}

bool HappyModLoader::is_native_mode() const noexcept {
    return bridge_ != nullptr && !private_mods_directory_.empty();
}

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
    if (package == packages_.end()) {
        set_error(error, "The mod package is not loaded by HappyModLoader.");
        return false;
    }
    if (runtime_.is_enabled(id)) {
        set_error(error, "Mod is already enabled.");
        return false;
    }
    for (const auto& dependency : package->second.manifest.dependencies) {
        if (packages_.find(dependency) == packages_.end() || !runtime_.is_enabled(dependency)) {
            set_error(error, "A required dependency is missing or disabled: " + dependency);
            return false;
        }
    }

    if (!is_native_mode()) return runtime_.enable_mod(id, error);

    std::string library_path;
    if (!extract_happy_package(package->second, private_mods_directory_, &library_path, error)) return false;

    auto module = std::make_unique<HappyNativeModule>();
    if (!module->load(library_path, bridge_->api(), error)) {
        std::error_code cleanup_error;
        fs::remove_all(fs::path(private_mods_directory_) / id, cleanup_error);
        return false;
    }

    if (!runtime_.enable_mod(id, error)) {
        module->unload();
        std::error_code cleanup_error;
        fs::remove_all(fs::path(private_mods_directory_) / id, cleanup_error);
        return false;
    }

    native_modules_.emplace(id, std::move(module));
    if (error) error->clear();
    return true;
}

bool HappyModLoader::disable_mod(const std::string& id, std::string* error) {
    if (packages_.find(id) == packages_.end()) {
        set_error(error, "The mod package is not loaded by HappyModLoader.");
        return false;
    }
    if (!runtime_.is_enabled(id)) {
        set_error(error, "Mod is not enabled.");
        return false;
    }
    for (const auto& item : packages_) {
        if (item.first == id || !runtime_.is_enabled(item.first)) continue;
        for (const auto& dependency : item.second.manifest.dependencies) {
            if (dependency == id) {
                set_error(error, "Another enabled mod depends on this mod: " + item.first);
                return false;
            }
        }
    }

    // Notify the runtime while the module is still present; then run its shutdown.
    if (!runtime_.disable_mod(id, error)) return false;
    const auto native = native_modules_.find(id);
    if (native != native_modules_.end()) {
        native->second->unload();
        native_modules_.erase(native);
        std::error_code cleanup_error;
        fs::remove_all(fs::path(private_mods_directory_) / id, cleanup_error);
    }
    if (error) error->clear();
    return true;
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
