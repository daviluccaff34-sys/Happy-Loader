#pragma once

#include <cstdint>
#include <functional>
#include <map>
#include <mutex>
#include <string>
#include <vector>

namespace happy {

class HappyEventBus {
public:
    using EventCallback = std::function<void(const std::string& event_name,
                                             const std::string& payload)>;
    using SubscriptionId = std::uint64_t;

    SubscriptionId subscribe(const std::string& event_name, EventCallback callback);
    bool unsubscribe(SubscriptionId id);
    std::size_t emit(const std::string& event_name,
                     const std::string& payload = {}) const;
    std::size_t subscriber_count(const std::string& event_name) const;

private:
    struct Subscription {
        SubscriptionId id;
        std::string event_name;
        EventCallback callback;
    };

    mutable std::mutex mutex_;
    std::map<SubscriptionId, Subscription> subscriptions_;
    SubscriptionId next_id_ = 1;
};

} // namespace happy
