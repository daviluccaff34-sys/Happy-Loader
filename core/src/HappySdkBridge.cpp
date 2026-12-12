#include "happy/core/HappySdkBridge.hpp"
#include <string>
namespace happy {
HappySdkBridge* HappySdkBridge::active_bridge_ = nullptr;
HappySdkBridge::HappySdkBridge(HappyRuntime& runtime, HappyLogFn log, HappyGetGameVersionFn get_game_version) : runtime_(runtime) {
 event_api_.struct_size=sizeof(HappyEventApi); event_api_.api_version=HAPPY_EVENT_API_VERSION;
 event_api_.subscribe=&subscribe_event; event_api_.unsubscribe=&unsubscribe_event; event_api_.emit=&emit_event;
 api_.struct_size=sizeof(HappyApi); api_.abi_version=HAPPY_MOD_ABI_VERSION; api_.log=log; api_.get_game_version=get_game_version; api_.events=&event_api_;
 active_bridge_=this;
}
HappySdkBridge::~HappySdkBridge(){ if(active_bridge_==this) active_bridge_=nullptr; }
const HappyApi* HappySdkBridge::api() const noexcept { return &api_; }
uint64_t HappySdkBridge::subscribe_event(const char* name, HappyEventCallbackFn callback, void* user_data) {
 auto* bridge=active_bridge_; if (!bridge || !name || name[0]==0 || !callback) return 0;
 return bridge->runtime_.events().subscribe(name,[callback,user_data](const std::string& event,const std::string& payload){ callback(event.c_str(),payload.c_str(),user_data); });
}
int32_t HappySdkBridge::unsubscribe_event(uint64_t id) { auto* bridge=active_bridge_; if (!bridge || id==0) return -1; return bridge->runtime_.events().unsubscribe(id)?0:-1; }
int32_t HappySdkBridge::emit_event(const char* name,const char* payload) { auto* bridge=active_bridge_; if(!bridge || !name || name[0]==0) return -1; bridge->runtime_.events().emit(name,payload?payload:""); return 0; }
}
