package com.foodpe.backend.dto;

import com.foodpe.backend.model.Subscription;
import java.util.List;
import java.util.stream.Collectors;

public class SubscriptionDashboardDTO {
    private List<SubscriptionResponseDTO> subscriptions;

    // FIX: Changed map() to pass the entire Subscription object to the
    // SubscriptionResponseDTO constructor, which correctly maps all fields.
    public SubscriptionDashboardDTO(List<Subscription> subs) {
        this.subscriptions = subs.stream()
                .map(s -> new SubscriptionResponseDTO(s)) 
                .collect(Collectors.toList());
    }

    public List<SubscriptionResponseDTO> getSubscriptions() {
        return subscriptions;
    }
    
    // Setter needed for serialization frameworks like Jackson
    public void setSubscriptions(List<SubscriptionResponseDTO> subscriptions) {
        this.subscriptions = subscriptions;
    }
}
