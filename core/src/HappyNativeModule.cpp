#include "happy/core/HappyNativeModule.hpp"
#include <cstddef>
#include <cstdint>
#include <utility>
#if defined(__ANDROID__) || defined(__linux__) || defined(__APPLE__)
#include <dlfcn.h>
#define HAPPY_HAS_DLOPEN 1
#else
#define HAPPY_HAS_DLOPEN 0
#endif
namespace happy {
namespace {
void set_error(std::string* error, const std::string& message) { if (error) *error = message; }
}
HappyNativeModule::~HappyNativeModule() { unload(); }
HappyNativeModule::HappyNativeModule(HappyNativeModule&& other) noexcept
    : handle_(other.handle_), shutdown_(other.shutdown_), initialized_(other.initialized_), path_(std::move(other.path_)) {
    other.handle_ = nullptr; other.shutdown_ = nullptr; other.initialized_ = false;
}
HappyNativeModule& HappyNativeModule::operator=(HappyNativeModule&& other) noexcept {
    if (this == &other) return *this;
    unload();
    handle_ = other.handle_; shutdown_ = other.shutdown_; initialized_ = other.initialized_; path_ = std::move(other.path_);
    other.handle_ = nullptr; other.shutdown_ = nullptr; other.initialized_ = false;
    return *this;
}
bool HappyNativeModule::load(const std::string& library_path, const HappyApi* api, std::string* error) {
    if (handle_) { set_error(error, "A native module is already loaded in this object."); return false; }
    if (library_path.empty() || !api) { set_error(error, "A library path and HappyApi pointer are required."); return false; }
    if (api->struct_size < offsetof(HappyApi, events) || api->abi_version != HAPPY_MOD_ABI_VERSION) {
        set_error(error, "The host Happy API structure or ABI version is incompatible."); return false;
    }
#if HAPPY_HAS_DLOPEN
    void* handle = dlopen(library_path.c_str(), RTLD_NOW | RTLD_LOCAL);
    if (!handle) {
        const char* detail = dlerror();
        set_error(error, std::string("Could not open native library: ") + (detail ? detail : "unknown loader error"));
        return false;
    }
    dlerror();
    auto init = reinterpret_cast<int32_t (*)(const HappyApi*)>(dlsym(handle, "happy_mod_init"));
    const char* init_error = dlerror();
    if (init_error || !init) {
        set_error(error, std::string("Missing happy_mod_init: ") + (init_error ? init_error : "symbol not found"));
        dlclose(handle); return false;
    }
    dlerror();
    auto shutdown = reinterpret_cast<void (*)()>(dlsym(handle, "happy_mod_shutdown"));
    const char* shutdown_error = dlerror();
    if (shutdown_error || !shutdown) {
        set_error(error, std::string("Missing happy_mod_shutdown: ") + (shutdown_error ? shutdown_error : "symbol not found"));
        dlclose(handle); return false;
    }
    if (init(api) != 0) {
        set_error(error, "happy_mod_init rejected the host API (non-zero return value).");
        dlclose(handle); return false;
    }
    handle_ = handle; shutdown_ = shutdown; initialized_ = true; path_ = library_path;
    if (error) error->clear();
    return true;
#else
    (void)library_path;
    set_error(error, "Native dynamic loading is not supported on this platform.");
    return false;
#endif
}
void HappyNativeModule::unload() noexcept {
#if HAPPY_HAS_DLOPEN
    if (handle_) { if (initialized_ && shutdown_) shutdown_(); dlclose(handle_); }
#endif
    handle_ = nullptr; shutdown_ = nullptr; initialized_ = false; path_.clear();
}
} // namespace happy
