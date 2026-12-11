#pragma once

/* Happy SDK v1: C-compatible native ABI. No Geode dependency. */
#include <stdint.h>

#if defined(__GNUC__)
#define HAPPY_EXPORT __attribute__((visibility("default")))
#else
#define HAPPY_EXPORT
#endif

#ifdef __cplusplus
extern "C" {
#endif

#define HAPPY_SDK_VERSION 1u
#define HAPPY_MOD_ABI_VERSION 1u

typedef void (*HappyLogFn)(int32_t level, const char* message);
typedef const char* (*HappyGetGameVersionFn)(void);

typedef struct HappyApi {
    uint32_t struct_size;
    uint32_t abi_version;
    HappyLogFn log;
    HappyGetGameVersionFn get_game_version;
} HappyApi;

HAPPY_EXPORT int32_t happy_mod_init(const HappyApi* api);
HAPPY_EXPORT void happy_mod_shutdown(void);

#ifdef __cplusplus
}
#endif
