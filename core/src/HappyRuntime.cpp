#include "happy/core/HappyRuntime.hpp"

#include <utility>

namespace happy {
namespace {
void set_error(std::string* error, const char* message) {
    if (error) *error = message;
}
}

HappyEventBus& HappyRuntime::events() noexcept { return events_; }
const HappyEventBus& HappyRuntime::events() const noexcept { return events_; }

bool HappyRuntime::register_mod(ModInfo info, std::string* error) {
    if (info.id.empty() || info.name.empty() || info.version.empty()) {
        set_error(error, "Mod ID, name, and version are required.");
        return false;
    }
    const auto id = info.id;
    const auto inserted = mods_.emplace(id, RuntimeMod{std::move(info), ModState::Registered});
    if (!inserted.second) {
        set_error(error, "A mod with this ID is already registered.");
        return false;
    }
    if (error) error->clear();
    events_.emit("mod.registered", id);
    return true;
}

bool HappyRuntime::enable_mod(const std::string& id, std::string* error) {
    const auto found = mods_.find(id);
    if (found == mods_.end()) {
        set_error(error, "Mod is not registered.");
        return false;
    }
    if (found->second.state == ModState::Enabled) {
        set_error(error, "Mod is already enabled.");
        return false;
    }
    found->second.state = ModState::Enabled;
    if (error) error->clear();
    events_.emit("mod.enabled", id);
    return true;
}

bool HappyRuntime::disable_mod(const std::string& id, std::string* error) {
    const auto found = mods_.find(id);
    if (found == mods_.end()) {
        set_error(error, "Mod is not registered.");
        return false;
    }
    if (found->second.state != ModState::Enabled) {
        set_error(error, "Mod is not enabled.");
        return false;
    }
    found->second.state = ModState::Disabled;
    if (error) error->clear();
    events_.emit("mod.disabled", id);
    return true;
}

const ModInfo* HappyRuntime::find_mod(const std::string& id) const {
    const auto found = mods_.find(id);
    return found == mods_.end() ? nullptr : &found->second.info;
}

bool HappyRuntime::is_enabled(const std::string& id) const {
    const auto found = mods_.find(id);
    return found != mods_.end() && found->second.state == ModState::Enabled;
}

std::size_t HappyRuntime::mod_count() const noexcept { return mods_.size(); }

std::vector<std::string> HappyRuntime::enabled_mods() const {
    std::vector<std::string> result;
    for (const auto& item : mods_)
        if (item.second.state == ModState::Enabled) result.push_back(item.first);
    return result;
}

} // namespace happy
