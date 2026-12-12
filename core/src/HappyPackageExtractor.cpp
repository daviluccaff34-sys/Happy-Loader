#include "happy/core/HappyPackageExtractor.hpp"
#include <miniz.h>
#include <cstdint>
#include <filesystem>
#include <fstream>
#include <string>
namespace happy {
namespace fs = std::filesystem;
namespace {
constexpr std::uint64_t kMaxFiles = 2048;
constexpr std::uint64_t kMaxFileBytes = 64ull * 1024ull * 1024ull;
constexpr std::uint64_t kMaxTotalBytes = 256ull * 1024ull * 1024ull;
void fail(std::string* error, const std::string& message) { if (error) *error = message; }
bool safe_path(const std::string& path) {
    if (path.empty() || path.front() == '/' || path.front() == '\\' || path.find('\\') != std::string::npos || path.find(':') != std::string::npos) return false;
    std::size_t start = 0;
    while (start < path.size()) {
        const auto end = path.find('/', start);
        const auto part = path.substr(start, end == std::string::npos ? std::string::npos : end - start);
        if (part.empty() || part == "." || part == "..") return false;
        if (end == std::string::npos) break;
        start = end + 1;
    }
    return true;
}
bool ensure_safe_directory(const fs::path& root, const fs::path& relative_parent, fs::path& output, std::string* error) {
    fs::path current = root;
    for (const auto& part : relative_parent) {
        current /= part;
        std::error_code ec;
        const auto status = fs::symlink_status(current, ec);
        if (!ec && fs::is_symlink(status)) { fail(error, "Extraction path contains a symbolic link."); return false; }
        ec.clear();
        if (!fs::exists(current, ec)) {
            if (!fs::create_directory(current, ec) || ec) { fail(error, "Could not create an extraction directory."); return false; }
        } else if (ec || !fs::is_directory(current, ec) || ec) {
            fail(error, "An extraction path component is not a directory."); return false;
        }
    }
    output = current;
    return true;
}
}
bool extract_happy_package(const HappyPackage& package, const std::string& private_mods_directory, std::string* extracted_library_path, std::string* error) {
    if (!extracted_library_path || package.file_path.empty() || package.manifest.id.empty() || private_mods_directory.empty()) {
        fail(error, "Package, output path, and private directory are required."); return false;
    }
    std::error_code ec;
    fs::create_directories(private_mods_directory, ec);
    if (ec) { fail(error, "Could not create the private mods directory."); return false; }
    const fs::path root = fs::canonical(private_mods_directory, ec);
    if (ec || !fs::is_directory(root)) { fail(error, "The private mods path is not a valid directory."); return false; }
    const fs::path mod_root = root / package.manifest.id;
    if (fs::exists(mod_root, ec)) { fail(error, "The destination for this mod already exists."); return false; }
    if (ec || !fs::create_directory(mod_root, ec) || ec) { fail(error, "Could not create the mod extraction directory."); return false; }

    mz_zip_archive archive{};
    if (!mz_zip_reader_init_file(&archive, package.file_path.c_str(), 0)) {
        fs::remove_all(mod_root, ec); fail(error, "Could not reopen the .happy package."); return false;
    }
    bool ok = true;
    std::uint64_t total = 0;
    const mz_uint count = mz_zip_reader_get_num_files(&archive);
    if (count > kMaxFiles) { fail(error, "Package contains too many entries."); ok = false; }
    for (mz_uint i = 0; ok && i < count; ++i) {
        mz_zip_archive_file_stat stat{};
        if (!mz_zip_reader_file_stat(&archive, i, &stat)) { fail(error, "Could not read ZIP entry metadata."); ok = false; break; }
        if (stat.m_is_directory) continue;
        const std::string name(stat.m_filename);
        if (!safe_path(name) || stat.m_is_encrypted || !stat.m_is_supported) { fail(error, "Package contains an unsafe or unsupported entry."); ok = false; break; }
        if (stat.m_uncomp_size > kMaxFileBytes || total > kMaxTotalBytes - stat.m_uncomp_size) {
            fail(error, "Package exceeds extraction size limits."); ok = false; break;
        }
        total += stat.m_uncomp_size;
        const fs::path relative(name);
        fs::path parent;
        if (!ensure_safe_directory(mod_root, relative.parent_path(), parent, error)) { ok = false; break; }
        const fs::path destination = parent / relative.filename();
        if (fs::exists(destination, ec) || ec) { fail(error, "Package contains a duplicate or conflicting destination."); ok = false; break; }
        size_t extracted_size = 0;
        void* data = mz_zip_reader_extract_to_heap(&archive, i, &extracted_size, 0);
        if (!data || extracted_size != stat.m_uncomp_size) {
            if (data) mz_free(data);
            fail(error, "Could not extract a complete package entry."); ok = false; break;
        }
        std::ofstream stream(destination, std::ios::binary | std::ios::out);
        if (!stream) { mz_free(data); fail(error, "Could not write an extracted package entry."); ok = false; break; }
        stream.write(static_cast<const char*>(data), static_cast<std::streamsize>(extracted_size));
        stream.close();
        mz_free(data);
        if (!stream) { fail(error, "Writing an extracted package entry failed."); ok = false; break; }
    }
    mz_zip_reader_end(&archive);
    if (ok) {
        const fs::path library = mod_root / fs::path(package.manifest.library);
        if (!fs::is_regular_file(library, ec) || ec) { fail(error, "The declared native library was not extracted."); ok = false; }
        else *extracted_library_path = library.string();
    }
    if (!ok) { fs::remove_all(mod_root, ec); return false; }
    if (error) error->clear();
    return true;
}
} // namespace happy
