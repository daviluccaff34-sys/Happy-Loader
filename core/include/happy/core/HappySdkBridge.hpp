#pragma once
#include "happy/core/HappyRuntime.hpp"
#include <happy/sdk.h>
namespace happy {
class HappySdkBridge {
public:
 explicit HappySdkBridge(HappyRuntime& runtime, HappyLogFn log = nullptr, HappyGetGameVersionFn get_game_version = nullptr);
 ~HappySdkBridge();
 HappySdkBridge(const HappySdkBridge&) = delete;
 HappySdkBridge& operator=(const HappySdkBridge&) = delete;
 const HappyApi* api() const noexcept;
private:
 static uint64_t subscribe_event(const char*, HappyEventCallbackFn, void*);
 static int32_t unsubscribe_event(uint64_t);
 static int32_t emit_event(const char*, const char*);
 HappyRuntime& runtime_;
 HappyEventApi event_api_{};
 HappyApi api_{};
 static HappySdkBridge* active_bridge_;
};
}
