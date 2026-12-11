#include "happy/core/HappyManifest.hpp"

#include <algorithm>

namespace happy {
namespace {

void fail(std::string* error, const char* message) {
    if (error != nullptr) *error = message;
}

bool valid_id(const std::string& id) {
    if (id.empty()) return false;
    for (const char c : id) {
        if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') ||
              c == '.' || c == '_' || c == '-')) return false;
    }
    return true;
}

bool safe_relative_path(const std::string& path) {
    if (path.empty() || path.front() == '/' || path.front() == '\\') return false;
    if (path.find('\\') != std::string::npos) return false;
    if (path.find(':') != std::string::npos) return false;

    std::size_t start = 0;
    while (start <= path.size()) {
        const std::size_t end = path.find('/', start);
        const std::string segment = path.substr(
            start, end == std::string::npos ? std::string::npos : end - start);
        if (segment.empty() || segment == "." || segment == "..") return false;
        if (end == std::string::npos) break;
        start = end + 1;
    }
    return true;
}

bool contains(const std::vector<std::string>& values, const std::string& value) {
    return std::find(values.begin(), values.end(), value) != values.end();
}

} // namespace

bool validate_manifest(
    const HappyManifest& m,
    const std::vector<std::string>& package_paths,
    const std::string& installed_game_version,
    std::string* error
) {
    if (m.format_version != 1) {
        fail(error, "Unsupported .happy format version.");
        return false;
    }
    if (!valid_id(m.id)) {
        fail(error, "Mod ID is empty or contains unsupported characters.");
        return false;
    }
    if (m.name.empty() || m.version.empty() || m.author.empty()) {
        fail(error, "Manifest name, version, and author are required.");
        return false;
    }
    if (m.platform != "android") {
        fail(error, "This .happy format version supports Android only.");
        return false;
    }
    if (!contains(m.architectures, "arm64-v8a")) {
        fail(error, "The package does not declare the required arm64-v8a architecture.");
        return false;
    }
    if (installed_game_version.empty() ||
        !contains(m.game_versions, installed_game_version)) {
        fail(error, "The mod does not declare compatibility with this game version.");
        return false;
    }
    if (!safe_relative_path(m.library)) {
        fail(error, "The library path is not a safe relative package path.");
        return false;
    }
    if (m.library.size() < 4 ||
        m.library.compare(m.library.size() - 3, 3, ".so") != 0) {
        fail(error, "The native library path must end in .so.");
        return false;
    }
    if (!contains(package_paths, m.library)) {
        fail(error, "The declared native library is missing from the package.");
        return false;
    }
    if (!m.assets.empty() && !safe_relative_path(m.assets)) {
        fail(error, "The assets path is not a safe relative package path.");
        return false;
    }
    for (const auto& dependency : m.dependencies) {
        if (!valid_id(dependency)) {
            fail(error, "A dependency ID contains unsupported characters.");
            return false;
        }
    }

    if (error != nullptr) error->clear();
    return true;
}

} // namespace happy
