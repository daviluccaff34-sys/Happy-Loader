#include "happy/core/HappyModLoader.hpp"
#include <miniz.h>
#include <cassert>
#include <cstdio>
#include <string>

static void make_package(const char* path, const char* id, const char* dependencies = "[]") {
    const std::string manifest = std::string(R"({"format_version":1,"id":")") + id +
        R"(","name":"Loader Test","version":"1.0.0","author":"Tests",)"
        R"("game_versions":["2.2091"],"platform":"android",)"
        R"("architectures":["arm64-v8a"],)"
        R"("library":"binaries/android/arm64-v8a/libtest.so",)"
        R"("dependencies":)" + dependencies + "}";
    const char library[] = "test-placeholder-not-executable";
    mz_zip_archive archive{};
    assert(mz_zip_writer_init_file(&archive, path, 0));
    assert(mz_zip_writer_add_mem(&archive, "manifest.json", manifest.data(), manifest.size(), MZ_BEST_COMPRESSION));
    assert(mz_zip_writer_add_mem(&archive, "binaries/android/arm64-v8a/libtest.so", library, sizeof(library), MZ_BEST_COMPRESSION));
    assert(mz_zip_writer_finalize_archive(&archive));
    assert(mz_zip_writer_end(&archive));
}
int main() {
    make_package("happy_loader_base.happy", "test.base");
    make_package("happy_loader_child.happy", "test.child", R"(["test.base"])");
    happy::HappyRuntime runtime;
    happy::HappyModLoader loader(runtime);
    std::string error;
    assert(loader.load_package("happy_loader_base.happy", "2.2091", &error));
    assert(loader.load_package("happy_loader_child.happy", "2.2091", &error));
    assert(loader.loaded_mods().size() == 2);
    assert(loader.find_package("test.child") != nullptr);
    assert(!loader.enable_mod("test.child", &error));
    assert(error.find("dependency") != std::string::npos);
    assert(loader.enable_mod("test.base", &error));
    assert(loader.enable_mod("test.child", &error));
    assert(!loader.disable_mod("test.base", &error));
    assert(loader.disable_mod("test.child", &error));
    assert(loader.disable_mod("test.base", &error));
    assert(!loader.load_package("happy_loader_base.happy", "2.2091", &error));
    assert(!error.empty());
    std::remove("happy_loader_base.happy");
    std::remove("happy_loader_child.happy");
    return 0;
}
