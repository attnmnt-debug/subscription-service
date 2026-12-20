package com.example.subscriptionservice.dto;

import com.example.subscriptionservice.entity.Subscription;
import com.example.subscriptionservice.entity.SubscriptionType;

import java.time.Instant;

public record SubscriptionResponse(
        String login,
        SubscriptionType type,
        Instant expired_at
) {
    public static SubscriptionResponse from(Subscription sub) {
        return new SubscriptionResponse(
                sub.getUserLogin(),
                sub.getSubscriptionType(),
                sub.getExpiresAt()
        );
    }
}
