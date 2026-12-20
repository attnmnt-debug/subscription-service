package com.example.subscriptionservice.repository;

import com.example.subscriptionservice.entity.Subscription;
import com.example.subscriptionservice.entity.SubscriptionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, String> {

    List<Subscription> findAllBySubscriptionTypeAndExpiresAtBefore(SubscriptionType type, Instant now);
}
