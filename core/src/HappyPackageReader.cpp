#include "happy/core/HappyPackageReader.hpp"

#include <miniz.h>
#include <nlohmann/json.hpp>

#include <exception>
#include <utility>
#include <utility>

namespace happy {
namespace {

using Json = nlohmann::json;

void fail(std::string* error, const std::string& message) {
    if (error != nullptr) *error = message;
}

bool read_string(const Json& object, const char* key, std::string& output,
                 bool required, std::string* error) {
    const auto it = object.find(key);
    if (it == object.end()) {
        if (required) fail(error, std::string("Missing manifest field: ") + key);
        return !required;
    }
    if (!it->is_string()) {
        fail(error, std::string("Manifest field must be a string: ") + key);
        return false;
    }
    output = it->get<std::string>();
    return true;
}

bool read_string_array(const Json& object, const char* key,
                       std::vector<std::string>& output, bool required,
                       std::string* error) {
    const auto it = object.find(key);
    if (it == object.end()) {
        if (required) fail(error, std::string("Missing manifest field: ") + key);
        return !required;
    }
    if (!it->is_array()) {
        fail(error, std::string("Manifest field must be an array: ") + key);
        return false;
    }
    for (const auto& value : *it) {
        if (!value.is_string()) {
            fail(error, std::string("Manifest array must contain only strings: ") + key);
            return false;
        }
        output.push_back(value.get<std::string>());
    }
    return true;
}

bool parse_manifest(const std::string& text, HappyManifest& manifest,
                    std::string* error) {
    Json json;
    try {
        json = Json::parse(text);
    } catch (const std::exception& ex) {
        fail(error, std::string("Invalid manifest.json: ") + ex.what());
        return false;
    }

    if (!json.is_object()) {
        fail(error, "manifest.json must contain a JSON object.");
        return false;
    }

    const auto format = json.find("format_version");
    if (format == json.end() || !format->is_number_integer()) {
        fail(error, "format_version must be an integer.");
        return false;
    }
    try {
        manifest.format_version = format->get<int>();
    } catch (const std::exception&) {
        fail(error, "format_version is outside the supported integer range.");
        return false;
    }

    if (!read_string(json, "id", manifest.id, true, error) ||
        !read_string(json, "name", manifest.name, true, error) ||
        !read_string(json, "version", manifest.version, true, error) ||
        !read_string(json, "author", manifest.author, true, error) ||
        !read_string_array(json, "game_versions", manifest.game_versions, true, error) ||
        !read_string(json, "platform", manifest.platform, true, error) ||
        !read_string_array(json, "architectures", manifest.architectures, true, error) ||
        !read_string(json, "library", manifest.library, true, error) ||
        !read_string(json, "description", manifest.description, false, error) ||
        !read_string(json, "assets", manifest.assets, false, error) ||
        !read_string_array(json, "dependencies", manifest.dependencies, false, error)) {
        return false;
    }
    return true;
}

bool safe_archive_path(const std::string& path) {
    if (path.empty() || path.front() == '/' || path.front() == '\\') return false;
    if (path.find('\\') != std::string::npos || path.find(':') != std::string::npos)
        return false;

    std::size_t start = 0;
    while (start < path.size()) {
        const std::size_t end = path.find('/', start);
        const std::string segment = path.substr(
            start, end == std::string::npos ? std::string::npos : end - start);
        if (segment.empty() || segment == "." || segment == "..") return false;
        if (end == std::string::npos) break;
        start = end + 1;
    }
    return true;
}

} // namespace

bool open_happy_package(
    const std::string& package_file,
    const std::string& installed_game_version,
    HappyPackage* output,
    std::string* error
) {
    if (output == nullptr) {
        fail(error, "Output package pointer is null.");
        return false;
    }

    mz_zip_archive archive{};
    if (!mz_zip_reader_init_file(&archive, package_file.c_str(), 0)) {
        fail(error, "Could not open .happy file as a ZIP archive.");
        return false;
    }

    HappyPackage candidate;
    candidate.file_path = package_file;
    bool ok = true;
    int manifest_index = -1;

    const mz_uint count = mz_zip_reader_get_num_files(&archive);
    for (mz_uint i = 0; i < count; ++i) {
        mz_zip_archive_file_stat stat{};
        if (!mz_zip_reader_file_stat(&archive, i, &stat)) {
            fail(error, "Could not read ZIP entry metadata.");
            ok = false;
            break;
        }

        const std::string path(stat.m_filename);
        if (stat.m_is_directory) continue;
        if (stat.m_is_encrypted || !stat.m_is_supported) {
            fail(error, "Package contains an encrypted or unsupported ZIP entry.");
            ok = false;
            break;
        }
        if (!safe_archive_path(path)) {
            fail(error, "Package contains an unsafe file path.");
            ok = false;
            break;
        }

        candidate.files.push_back(path);
        if (path == "manifest.json") {
            if (stat.m_uncomp_size > 1024 * 1024) {
                fail(error, "manifest.json exceeds the 1 MiB size limit.");
                ok = false;
                break;
            }
            if (manifest_index != -1) {
                fail(error, "Package contains duplicate root manifest.json entries.");
                ok = false;
                break;
            }
            manifest_index = static_cast<int>(i);
        }
    }

    if (ok && manifest_index < 0) {
        fail(error, "Package does not contain manifest.json at its root.");
        ok = false;
    }

    if (ok) {
        size_t manifest_size = 0;
        void* raw = mz_zip_reader_extract_to_heap(
            &archive, static_cast<mz_uint>(manifest_index), &manifest_size, 0);
        if (raw == nullptr || manifest_size > 1024 * 1024) {
            if (raw != nullptr) mz_free(raw);
            fail(error, "Could not extract manifest.json within the 1 MiB limit.");
            ok = false;
        } else {
            const std::string manifest_text(static_cast<const char*>(raw), manifest_size);
            mz_free(raw);
            ok = parse_manifest(manifest_text, candidate.manifest, error);
        }
    }

    if (ok) {
        ok = validate_manifest(candidate.manifest, candidate.files,
                               installed_game_version, error);
    }

    mz_zip_reader_end(&archive);
    if (!ok) return false;

    *output = std::move(candidate);
    if (error != nullptr) error->clear();
    return true;
}

} // namespace happy
