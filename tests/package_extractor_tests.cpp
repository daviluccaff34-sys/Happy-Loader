#include "happy/core/HappyPackageExtractor.hpp"
#include <miniz.h>
#include <cassert>
#include <filesystem>
#include <cstdio>
#include <string>
int main() {
    const char* package_path = "happy_extractor_test.happy";
    const char* manifest = R"({"format_version":1,"id":"extract.test","name":"Extractor Test","version":"1.0.0","author":"Tests","game_versions":["2.2091"],"platform":"android","architectures":["arm64-v8a"],"library":"binaries/android/arm64-v8a/libtest.so"})";
    const char library[] = "not-an-executable-test-placeholder";
    mz_zip_archive archive{};
    assert(mz_zip_writer_init_file(&archive, package_path, 0));
    assert(mz_zip_writer_add_mem(&archive, "manifest.json", manifest, std::char_traits<char>::length(manifest), MZ_BEST_COMPRESSION));
    assert(mz_zip_writer_add_mem(&archive, "binaries/android/arm64-v8a/libtest.so", library, sizeof(library), MZ_BEST_COMPRESSION));
    assert(mz_zip_writer_finalize_archive(&archive));
    assert(mz_zip_writer_end(&archive));
    happy::HappyPackage package;
    std::string error;
    assert(happy::open_happy_package(package_path, "2.2091", &package, &error));
    const auto root = std::filesystem::temp_directory_path() / "happy_extractor_test_root";
    std::filesystem::remove_all(root);
    std::string library_path;
    assert(happy::extract_happy_package(package, root.string(), &library_path, &error));
    assert(std::filesystem::is_regular_file(library_path));
    assert(!happy::extract_happy_package(package, root.string(), &library_path, &error));
    std::filesystem::remove_all(root);
    std::remove(package_path);
    return 0;
}
