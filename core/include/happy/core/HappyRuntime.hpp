#pragma once

#include "happy/core/HappyEventBus.hpp"
#include "happy/core/ModInfo.hpp"

#include <map>
#include <string>
#include <vector>

namespace happy {

enum class ModState {
    Registered,
    Enabled,
    Disabled
};

class HappyRuntime {
public:
    HappyEventBus& events() noexcept;
    const HappyEventBus& events() const noexcept;

    bool register_mod(ModInfo info, std::string* error = nullptr);
    bool enable_mod(const std::string& id, std::string* error = nullptr);
    bool disable_mod(const std::string& id, std::string* error = nullptr);

    const ModInfo* find_mod(const std::string& id) const;
    bool is_enabled(const std::string& id) const;
    std::size_t mod_count() const noexcept;
    std::vector<std::string> enabled_mods() const;

private:
    struct RuntimeMod {
        ModInfo info;
        ModState state = ModState::Registered;
    };

    HappyEventBus events_;
    std::map<std::string, RuntimeMod> mods_;
};

} // namespace happy
