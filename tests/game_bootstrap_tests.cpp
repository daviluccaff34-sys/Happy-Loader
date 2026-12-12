#include "happy/game_bootstrap.h"

#include <cassert>
#include <cstdint>
#include <string>

int main() {
    assert(happy_game_bootstrap_is_running() == 0);

    HappyGameBootstrapConfig invalid{};
    invalid.struct_size = sizeof(invalid);
    invalid.abi_version = HAPPY_GAME_BOOTSTRAP_ABI_VERSION;
    assert(happy_game_bootstrap_start(&invalid) == 0);
    assert(std::string(happy_game_bootstrap_last_error()).size() > 0);

    const char* version = "2.2091";
    const char* mods = "/tmp/happy-game-bootstrap-test-mods";
    HappyGameBootstrapConfig config{};
    config.struct_size = sizeof(config);
    config.abi_version = HAPPY_GAME_BOOTSTRAP_ABI_VERSION;
    config.game_version = version;
    config.private_mods_directory = mods;

    assert(happy_game_bootstrap_start(&config) == 1);
    assert(happy_game_bootstrap_is_running() == 1);
    assert(happy_game_bootstrap_start(&config) == 0);
    assert(happy_game_bootstrap_emit_event("game.bootstrap.ready", "{}") == 0);
    assert(happy_game_bootstrap_load_package(nullptr) == 0);
    assert(happy_game_bootstrap_disable_mod("missing.mod") == 0);

    happy_game_bootstrap_stop();
    assert(happy_game_bootstrap_is_running() == 0);
    assert(happy_game_bootstrap_enable_mod("missing.mod") == 0);
    return 0;
}
