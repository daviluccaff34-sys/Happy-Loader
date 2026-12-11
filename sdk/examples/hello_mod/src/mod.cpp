#include <happy/sdk.h>
namespace {
const HappyApi* g_api = nullptr;
uint64_t g_enabled_subscription = 0;
void on_mod_enabled(const char* event_name, const char* payload, void* user_data) {
    (void)event_name;
    (void)user_data;
    if (g_api != nullptr && g_api->log != nullptr)
        g_api->log(1, payload != nullptr ? payload : "A mod was enabled.");
}
}
extern "C" HAPPY_EXPORT int32_t happy_mod_init(const HappyApi* api) {
    if (api == nullptr || api->struct_size < sizeof(HappyApi) ||
        api->abi_version != HAPPY_MOD_ABI_VERSION || api->log == nullptr)
        return 1;
    g_api = api;
    g_api->log(1, "Hello from a Happy SDK mod!");
    if (g_api->get_game_version != nullptr) {
        const char* version = g_api->get_game_version();
        if (version != nullptr) g_api->log(1, version);
    }
    if (g_api->events != nullptr &&
        g_api->events->struct_size >= sizeof(HappyEventApi) &&
        g_api->events->api_version == HAPPY_EVENT_API_VERSION &&
        g_api->events->subscribe != nullptr) {
        g_enabled_subscription = g_api->events->subscribe("mod.enabled", on_mod_enabled, nullptr);
    }
    return 0;
}
extern "C" HAPPY_EXPORT void happy_mod_shutdown(void) {
    if (g_api != nullptr && g_api->events != nullptr &&
        g_enabled_subscription != 0 && g_api->events->unsubscribe != nullptr)
        g_api->events->unsubscribe(g_enabled_subscription);
    if (g_api != nullptr && g_api->log != nullptr)
        g_api->log(1, "Happy mod shutting down.");
    g_enabled_subscription = 0;
    g_api = nullptr;
}
