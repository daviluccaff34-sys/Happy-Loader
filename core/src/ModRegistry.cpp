#include "happy/core/ModRegistry.hpp"

#include <utility>

namespace happy {
namespace {

bool is_valid_id(std::string_view id) {
    if (id.empty()) {
        return false;
    }

    for (const char character : id) {
        const bool valid =
            (character >= 'a' && character <= 'z') ||
            (character >= '0' && character <= '9') ||
            character == '.' ||
            character == '_' ||
            character == '-';

        if (!valid) {
            return false;
        }
    }

    return true;
}

void set_error(std::string* error, const char* message) {
    if (error != nullptr) {
        *error = message;
    }
}

} // namespace

bool ModRegistry::add(ModInfo info, std::string* error) {
    if (!is_valid_id(info.id)) {
        set_error(error, "Mod ID is empty or contains unsupported characters.");
        return false;
    }

    if (info.name.empty()) {
        set_error(error, "Mod name cannot be empty.");
        return false;
    }

    if (info.version.empty()) {
        set_error(error, "Mod version cannot be empty.");
        return false;
    }

    const auto result = mods_.emplace(info.id, std::move(info));
    if (!result.second) {
        set_error(error, "A mod with this ID is already registered.");
        return false;
    }

    if (error != nullptr) {
        error->clear();
    }

    return true;
}

const ModInfo* ModRegistry::find(std::string_view id) const {
    const auto found = mods_.find(id);
    return found == mods_.end() ? nullptr : &found->second;
}

std::vector<ModInfo> ModRegistry::list() const {
    std::vector<ModInfo> result;
    result.reserve(mods_.size());

    for (const auto& entry : mods_) {
        result.push_back(entry.second);
    }

    return result;
}

std::size_t ModRegistry::size() const noexcept {
    return mods_.size();
}

} // namespace happy
