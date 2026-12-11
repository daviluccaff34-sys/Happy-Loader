#include "happy/core/HappyManifest.hpp"

#include <cassert>
#include <iostream>
#include <string>
#include <vector>

int main() {
    happy::HappyManifest manifest;
    manifest.format_version = 1;
    manifest.id = "example.hello";
    manifest.name = "Example Hello";
    manifest.version = "1.0.0";
    manifest.author = "Happy Team";
    manifest.game_versions = {"2.209", "2.2091"};
    manifest.platform = "android";
    manifest.architectures = {"arm64-v8a"};
    manifest.library = "binaries/android/arm64-v8a/libexample.so";
    manifest.dependencies = {};
    manifest.assets = "assets";

    const std::vector<std::string> paths = {
        "manifest.json",
        "binaries/android/arm64-v8a/libexample.so",
        "assets/icon.png"
    };

    std::string error;
    assert(happy::validate_manifest(manifest, paths, "2.2091", &error));
    assert(error.empty());

    assert(!happy::validate_manifest(manifest, paths, "2.2081", &error));
    assert(!error.empty());

    auto invalid = manifest;
    invalid.library = "../outside/libbad.so";
    assert(!happy::validate_manifest(invalid, paths, "2.2091", &error));

    invalid = manifest;
    invalid.library = "binaries/missing.so";
    assert(!happy::validate_manifest(invalid, paths, "2.2091", &error));

    invalid = manifest;
    invalid.architectures = {"armeabi-v7a"};
    assert(!happy::validate_manifest(invalid, paths, "2.2091", &error));

    invalid = manifest;
    invalid.format_version = 99;
    assert(!happy::validate_manifest(invalid, paths, "2.2091", &error));

    std::cout << "All Happy-Loader manifest validation tests passed.\n";
    return 0;
}
