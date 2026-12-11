#include <happy/sdk.h>

namespace { const HappyApi* g_api = nullptr; }

extern "C" HAPPY_EXPORT int32_t happy_mod_init(const HappyApi* api) {
    if (api == nullptr || api->struct_size < sizeof(HappyApi) ||
        api->abi_version != HAPPY_MOD_ABI_VERSION || api->log == nullptr) {
        return 1;
    }
    g_api = api;
    g_api->log(1, "Hello from a Happy SDK mod!");
    if (g_api->get_game_version != nullptr) {
        const char* version = g_api->get_game_version();
        if (version != nullptr) g_api->log(1, version);
    }
    return 0;
}

extern "C" HAPPY_EXPORT void happy_mod_shutdown(void) {
    if (g_api != nullptr && g_api->log != nullptr)
        g_api->log(1, "Happy mod shutting down.");
    g_api = nullptr;
}
