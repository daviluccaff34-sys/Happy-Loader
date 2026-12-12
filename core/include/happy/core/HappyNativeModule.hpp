#pragma once
#include <happy/sdk.h>
#include <string>
namespace happy {
// Caller keeps HappyApi and its runtime alive until unload().
class HappyNativeModule {
public:
    HappyNativeModule() = default;
    ~HappyNativeModule();
    HappyNativeModule(const HappyNativeModule&) = delete;
    HappyNativeModule& operator=(const HappyNativeModule&) = delete;
    HappyNativeModule(HappyNativeModule&& other) noexcept;
    HappyNativeModule& operator=(HappyNativeModule&& other) noexcept;
    bool load(const std::string& library_path, const HappyApi* api, std::string* error = nullptr);
    void unload() noexcept;
    bool is_loaded() const noexcept { return handle_ != nullptr && initialized_; }
    const std::string& path() const noexcept { return path_; }
private:
    void* handle_ = nullptr;
    void (*shutdown_)() = nullptr;
    bool initialized_ = false;
    std::string path_;
};
} // namespace happy
