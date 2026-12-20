package com.example.subscriptionservice.dto;

import com.example.subscriptionservice.entity.SubscriptionType;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record UpdateSubscriptionRequest(
        @NotNull SubscriptionType type,
        Instant expiresAt
        ) {}
