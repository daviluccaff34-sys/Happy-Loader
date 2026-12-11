#include "happy/core/HappyEventBus.hpp"

#include <utility>

namespace happy {

HappyEventBus::SubscriptionId HappyEventBus::subscribe(
    const std::string& event_name, EventCallback callback) {
    if (event_name.empty() || !callback) return 0;

    std::lock_guard<std::mutex> lock(mutex_);
    const SubscriptionId id = next_id_++;
    subscriptions_.emplace(id, Subscription{id, event_name, std::move(callback)});
    return id;
}

bool HappyEventBus::unsubscribe(SubscriptionId id) {
    std::lock_guard<std::mutex> lock(mutex_);
    return subscriptions_.erase(id) != 0;
}

std::size_t HappyEventBus::emit(const std::string& event_name,
                                const std::string& payload) const {
    std::vector<EventCallback> callbacks;
    {
        std::lock_guard<std::mutex> lock(mutex_);
        for (const auto& item : subscriptions_) {
            if (item.second.event_name == event_name)
                callbacks.push_back(item.second.callback);
        }
    }

    for (const auto& callback : callbacks) {
        try {
            callback(event_name, payload);
        } catch (...) {
            // One faulty listener must not prevent other listeners from running.
        }
    }
    return callbacks.size();
}

std::size_t HappyEventBus::subscriber_count(const std::string& event_name) const {
    std::lock_guard<std::mutex> lock(mutex_);
    std::size_t count = 0;
    for (const auto& item : subscriptions_)
        if (item.second.event_name == event_name) ++count;
    return count;
}

} // namespace happy
