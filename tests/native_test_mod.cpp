#include <happy/sdk.h>
extern "C" HAPPY_EXPORT int32_t happy_mod_init(const HappyApi* api) {
    if (!api || api->abi_version != HAPPY_MOD_ABI_VERSION || !api->log) return -1;
    api->log(1, "Happy native test module initialized");
    return 0;
}
extern "C" HAPPY_EXPORT void happy_mod_shutdown(void) {}
