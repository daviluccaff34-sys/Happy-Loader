#pragma once

#include <stdint.h>
#include <happy/sdk.h>

#ifdef __cplusplus
extern "C" {
#endif

#define HAPPY_GAME_BOOTSTRAP_ABI_VERSION 1u

typedef struct HappyGameBootstrapConfig {
    uint32_t struct_size;
    uint32_t abi_version;
    const char* game_version;
    const char* private_mods_directory;
    HappyLogFn log;
} HappyGameBootstrapConfig;

/*
 * These functions must be called from the Geometry Dash process after this
 * library has been packaged with and loaded by the game-side integration.
 * They do not attach to another Android application.
 */
HAPPY_EXPORT int32_t happy_game_bootstrap_start(const HappyGameBootstrapConfig* config);
HAPPY_EXPORT void happy_game_bootstrap_stop(void);
HAPPY_EXPORT int32_t happy_game_bootstrap_is_running(void);
HAPPY_EXPORT int32_t happy_game_bootstrap_load_package(const char* package_path);
HAPPY_EXPORT int32_t happy_game_bootstrap_enable_mod(const char* mod_id);
HAPPY_EXPORT int32_t happy_game_bootstrap_disable_mod(const char* mod_id);
HAPPY_EXPORT int32_t happy_game_bootstrap_emit_event(const char* event_name, const char* payload);
HAPPY_EXPORT const char* happy_game_bootstrap_last_error(void);

#ifdef __cplusplus
}
#endif
