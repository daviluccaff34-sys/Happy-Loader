#include "happy/core/HappyModLoader.hpp"
#include <miniz.h>
#include <cassert>
#include <cstdio>
#include <filesystem>
#include <string>

namespace {
void host_log(int32_t, const char*) {}
void make_native_package(const char* package_path, const char* library_path) {
    const std::string manifest =
        R"({"format_version":1,"id":"test.native","name":"Native Lifecycle Test","version":"1.0.0","author":"Tests",)"
        R"("game_versions":["2.2091"],"platform":"android","architectures":["arm64-v8a"],)"
        R"("library":"binaries/android/arm64-v8a/libtest.so","dependencies":[]})";
    mz_zip_archive archive{};
    assert(mz_zip_writer_init_file(&archive, package_path, 0));
    assert(mz_zip_writer_add_mem(&archive, "manifest.json", manifest.data(), manifest.size(), MZ_BEST_COMPRESSION));
    assert(mz_zip_writer_add_file(&archive, "binaries/android/arm64-v8a/libtest.so",
                                  library_path, nullptr, 0, MZ_BEST_COMPRESSION));
    assert(mz_zip_writer_finalize_archive(&archive));
    assert(mz_zip_writer_end(&archive));
}
}

int main() {
    const char* package_path = "happy_native_lifecycle.happy";
    const char* mods_path = "happy_native_lifecycle_mods";
    make_native_package(package_path, HAPPY_TEST_MODULE_PATH);

    happy::HappyRuntime runtime;
    happy::HappySdkBridge bridge(runtime, &host_log);
    {
        happy::HappyModLoader loader(runtime, bridge, mods_path);
        std::string error;
        assert(loader.is_native_mode());
        assert(loader.load_package(package_path, "2.2091", &error));
        assert(loader.enable_mod("test.native", &error));
        assert(runtime.is_enabled("test.native"));
        assert(loader.disable_mod("test.native", &error));
        assert(!runtime.is_enabled("test.native"));
        assert(!std::filesystem::exists(std::filesystem::path(mods_path) / "test.native"));
    }

    std::remove(package_path);
    std::error_code ec;
    std::filesystem::remove_all(mods_path, ec);
    return 0;
}
