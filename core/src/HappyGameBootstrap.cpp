#include "happy/game_bootstrap.h"

#include "happy/core/HappyModLoader.hpp"
#include "happy/core/HappyRuntime.hpp"
#include "happy/core/HappySdkBridge.hpp"

#include <memory>
#include <mutex>
#include <string>
#include <utility>

namespace {
struct BootstrapState {
    happy::HappyRuntime runtime;
    std::string game_version;
    HappyLogFn log_callback = nullptr;
    happy::HappySdkBridge bridge;
    happy::HappyModLoader loader;

    BootstrapState(std::string version, std::string mods_directory, HappyLogFn log)
        : runtime(),
          game_version(std::move(version)),
          log_callback(log),
          bridge(runtime, log_callback, &get_game_version),
          loader(runtime, bridge, std::move(mods_directory)) {}

    static const char* get_game_version() {
        return active ? active->game_version.c_str() : "";
    }

    static BootstrapState* active;
};

BootstrapState* BootstrapState::active = nullptr;
std::unique_ptr<BootstrapState> state;
std::mutex state_mutex;
thread_local std::string last_error;

void set_error(std::string message) {
    last_error = std::move(message);
}

bool valid_text(const char* value) {
    return value != nullptr && value[0] != '\0';
}
} // namespace

extern "C" int32_t happy_game_bootstrap_start(const HappyGameBootstrapConfig* config) {
    std::lock_guard<std::mutex> lock(state_mutex);
    if (state) {
        set_error("Happy Game Bootstrap is already running.");
        return 0;
    }
    if (config == nullptr ||
        config->struct_size < sizeof(HappyGameBootstrapConfig) ||
        config->abi_version != HAPPY_GAME_BOOTSTRAP_ABI_VERSION ||
        !valid_text(config->game_version) ||
        !valid_text(config->private_mods_directory)) {
        set_error("Invalid Happy Game Bootstrap configuration.");
        return 0;
    }

    try {
        auto next = std::make_unique<BootstrapState>(
            config->game_version, config->private_mods_directory, config->log);
        BootstrapState::active = next.get();
        state = std::move(next);
        set_error({});
        return 1;
    } catch (const std::exception& exception) {
        BootstrapState::active = nullptr;
        set_error(exception.what());
        return 0;
    } catch (...) {
        BootstrapState::active = nullptr;
        set_error("Unknown error while starting Happy Game Bootstrap.");
        return 0;
    }
}

extern "C" void happy_game_bootstrap_stop(void) {
    std::lock_guard<std::mutex> lock(state_mutex);
    state.reset();
    BootstrapState::active = nullptr;
    set_error({});
}

extern "C" int32_t happy_game_bootstrap_is_running(void) {
    std::lock_guard<std::mutex> lock(state_mutex);
    return state ? 1 : 0;
}

extern "C" int32_t happy_game_bootstrap_load_package(const char* package_path) {
    std::lock_guard<std::mutex> lock(state_mutex);
    if (!state) {
        set_error("Happy Game Bootstrap is not running.");
        return 0;
    }
    if (!valid_text(package_path)) {
        set_error("Package path is empty.");
        return 0;
    }
    std::string error;
    if (!state->loader.load_package(package_path, state->game_version, &error)) {
        set_error(error.empty() ? "Could not load .happy package." : error);
        return 0;
    }
    set_error({});
    return 1;
}

extern "C" int32_t happy_game_bootstrap_enable_mod(const char* mod_id) {
    std::lock_guard<std::mutex> lock(state_mutex);
    if (!state) {
        set_error("Happy Game Bootstrap is not running.");
        return 0;
    }
    if (!valid_text(mod_id)) {
        set_error("Mod ID is empty.");
        return 0;
    }
    std::string error;
    if (!state->loader.enable_mod(mod_id, &error)) {
        set_error(error.empty() ? "Could not enable mod." : error);
        return 0;
    }
    set_error({});
    return 1;
}

extern "C" int32_t happy_game_bootstrap_disable_mod(const char* mod_id) {
    std::lock_guard<std::mutex> lock(state_mutex);
    if (!state) {
        set_error("Happy Game Bootstrap is not running.");
        return 0;
    }
    if (!valid_text(mod_id)) {
        set_error("Mod ID is empty.");
        return 0;
    }
    std::string error;
    if (!state->loader.disable_mod(mod_id, &error)) {
        set_error(error.empty() ? "Could not disable mod." : error);
        return 0;
    }
    set_error({});
    return 1;
}

extern "C" int32_t happy_game_bootstrap_emit_event(const char* event_name, const char* payload) {
    std::lock_guard<std::mutex> lock(state_mutex);
    if (!state) {
        set_error("Happy Game Bootstrap is not running.");
        return 0;
    }
    if (!valid_text(event_name)) {
        set_error("Event name is empty.");
        return 0;
    }
    const auto delivered = state->runtime.events().emit(event_name, payload ? payload : "");
    set_error({});
    return static_cast<int32_t>(delivered);
}

extern "C" const char* happy_game_bootstrap_last_error(void) {
    return last_error.c_str();
}
