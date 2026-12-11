#include "happy/core/HappyPackageReader.hpp"

#include <miniz.h>

#include <cassert>
#include <cstdio>
#include <iostream>
#include <string>

int main() {
    const char* package_path = "happy_reader_test.happy";
    const char* manifest = R"({
      "format_version": 1,
      "id": "test.reader",
      "name": "Reader Test",
      "version": "1.0.0",
      "author": "Happy Tests",
      "game_versions": ["2.209", "2.2091"],
      "platform": "android",
      "architectures": ["arm64-v8a"],
      "library": "binaries/android/arm64-v8a/libtest.so"
    })";
    const char library_data[] = "not-an-executable-test-placeholder";

    mz_zip_archive archive{};
    assert(mz_zip_writer_init_file(&archive, package_path, 0));
    assert(mz_zip_writer_add_mem(&archive, "manifest.json", manifest,
                                 std::char_traits<char>::length(manifest), MZ_BEST_COMPRESSION));
    assert(mz_zip_writer_add_mem(&archive,
        "binaries/android/arm64-v8a/libtest.so", library_data,
        sizeof(library_data), MZ_BEST_COMPRESSION));
    assert(mz_zip_writer_finalize_archive(&archive));
    assert(mz_zip_writer_end(&archive));

    happy::HappyPackage package;
    std::string error;
    assert(happy::open_happy_package(package_path, "2.2091", &package, &error));
    assert(package.manifest.id == "test.reader");
    assert(package.files.size() == 2);

    assert(!happy::open_happy_package(package_path, "2.2081", &package, &error));
    assert(!error.empty());

    std::remove(package_path);
    std::cout << "Happy package reader tests passed.\n";
    return 0;
}
