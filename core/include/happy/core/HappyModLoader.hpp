#pragma once

#include "happy/core/HappyNativeModule.hpp"
#include "happy/core/HappyPackageReader.hpp"
#include "happy/core/HappyRuntime.hpp"
#include "happy/core/HappySdkBridge.hpp"
#include <map>
#include <memory>
#include <string>
#include <vector>

namespace happy {

// Coordinates package validation, private extraction and native module lifecycle.
// The one-argument constructor retains metadata-only mode for tools/tests.
// Native execution requires the explicit bridge + private-directory constructor.
class HappyModLoader {
public:
    explicit HappyModLoader(HappyRuntime& runtime);
    HappyModLoader(HappyRuntime& runtime, HappySdkBridge& bridge, std::string private_mods_directory);
    ~HappyModLoader();

    HappyModLoader(const HappyModLoader&) = delete;
    HappyModLoader& operator=(const HappyModLoader&) = delete;

    bool load_package(const std::string& package_file, const std::string& installed_game_version, std::string* error = nullptr);
    bool enable_mod(const std::string& id, std::string* error = nullptr);
    bool disable_mod(const std::string& id, std::string* error = nullptr);
    bool is_native_mode() const noexcept;
    const HappyPackage* find_package(const std::string& id) const;
    std::vector<std::string> loaded_mods() const;

private:
    HappyRuntime& runtime_;
    HappySdkBridge* bridge_ = nullptr;
    std::string private_mods_directory_;
    std::map<std::string, HappyPackage> packages_;
    std::map<std::string, std::unique_ptr<HappyNativeModule>> native_modules_;
};
} // namespace happy
