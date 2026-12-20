package com.example.subscriptionservice.service;


import com.example.subscriptionservice.dto.SubscriptionExpiredEvent;
import com.example.subscriptionservice.dto.SubscriptionResponse;
import com.example.subscriptionservice.dto.UpdateSubscriptionRequest;
import com.example.subscriptionservice.entity.OutboxEvent;
import com.example.subscriptionservice.entity.Subscription;
import com.example.subscriptionservice.entity.SubscriptionType;
import com.example.subscriptionservice.repository.OutboxEventRepository;
import com.example.subscriptionservice.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    @Value("${app.kafka.topics.subscription-expired}")
    private String subscriptionExpiredTopic;

    @Transactional(readOnly = true)
    public SubscriptionResponse getSubscription(String login) {
        return subscriptionRepository.findById(login)
                .map(SubscriptionResponse::from)
                .orElseGet(() -> new SubscriptionResponse(login, SubscriptionType.FREE, null));
    }

    @Transactional
    public SubscriptionResponse updateSubscription(String login, UpdateSubscriptionRequest request) {
        Instant now = Instant.now();
        Subscription subscription = subscriptionRepository.findById(login)
                .orElseGet(() -> Subscription.builder().userLogin(login).build());

        subscription.setSubscriptionType(request.type());
        subscription.setExpiresAt(request.type() == SubscriptionType.FREE ? null : request.expiresAt());
        subscription.setUpdatedAt(now);

        subscriptionRepository.save(subscription);
        log.info("Обновлена подписка для {}: тип={}, expiresAt={}", login, request.type(), subscription.getExpiresAt());
        return SubscriptionResponse.from(subscription);
    }

    @Transactional
    public void processExpiredSubscription() {
        Instant now = Instant.now();
        List<Subscription> expired = subscriptionRepository.findAllBySubscriptionTypeAndExpiresAtBefore(SubscriptionType.PAID, now);

        if(expired.isEmpty()) {
            return;
        }

        for(Subscription sub : expired) {
            sub.setSubscriptionType(SubscriptionType.FREE);
            sub.setExpiresAt(null);
            sub.setUpdatedAt(now);

            SubscriptionExpiredEvent event = new SubscriptionExpiredEvent(sub.getUserLogin());
            OutboxEvent outbox = OutboxEvent.builder()
                    .id(UUID.randomUUID())
                    .topic(subscriptionExpiredTopic)
                    .messageKey(sub.getUserLogin())
                    .payload(objectMapper.writeValueAsString(event))
                    .createdAt(now)
                    .build();
            outboxEventRepository.save(outbox);

            log.info("Подписка пользователя {} истеклав -> переведена в FREE, событие добавлено в Outbox", sub.getUserLogin());
        }

        subscriptionRepository.saveAll(expired);
    }
}
