#include "happy/core/HappyNativeModule.hpp"
#include <cassert>
#include <string>
namespace { void test_log(int32_t, const char*) {} }
int main() {
    HappyApi api{};
    api.struct_size = sizeof(HappyApi); api.abi_version = HAPPY_MOD_ABI_VERSION; api.log = &test_log;
    happy::HappyNativeModule module;
    std::string error;
    assert(module.load(HAPPY_TEST_MODULE_PATH, &api, &error));
    assert(module.is_loaded());
    assert(module.path() == HAPPY_TEST_MODULE_PATH);
    assert(!module.load(HAPPY_TEST_MODULE_PATH, &api, &error));
    assert(!error.empty());
    module.unload();
    assert(!module.is_loaded());
    assert(module.path().empty());
    assert(!module.load("", &api, &error));
    assert(!module.is_loaded());
    return 0;
}
