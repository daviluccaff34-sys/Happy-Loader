#pragma once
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
#define HAPPY_EVENT_API_VERSION 1u
typedef void (*HappyLogFn)(int32_t level, const char* message);
typedef const char* (*HappyGetGameVersionFn)(void);
/* Strings passed to callbacks are valid only for the duration of the call. */
typedef void (*HappyEventCallbackFn)(const char* event_name, const char* payload, void* user_data);
typedef uint64_t (*HappyEventSubscribeFn)(const char* event_name, HappyEventCallbackFn callback, void* user_data);
typedef int32_t (*HappyEventUnsubscribeFn)(uint64_t subscription_id);
typedef int32_t (*HappyEventEmitFn)(const char* event_name, const char* payload);
typedef struct HappyEventApi {
    uint32_t struct_size;
    uint32_t api_version;
    HappyEventSubscribeFn subscribe;
    HappyEventUnsubscribeFn unsubscribe;
    HappyEventEmitFn emit;
} HappyEventApi;
typedef struct HappyApi {
    uint32_t struct_size;
    uint32_t abi_version;
    HappyLogFn log;
    HappyGetGameVersionFn get_game_version;
    /* Optional: check for NULL before using. */
    const HappyEventApi* events;
} HappyApi;
HAPPY_EXPORT int32_t happy_mod_init(const HappyApi* api);
HAPPY_EXPORT void happy_mod_shutdown(void);
#ifdef __cplusplus
}
#endif
