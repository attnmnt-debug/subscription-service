package com.example.subscriptionservice.scheduler;


import com.example.subscriptionservice.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SubscriptionExpirationScheduler {

    private final SubscriptionService subscriptionService;

    @Scheduled(fixedRate = 30000)
    @SchedulerLock(
            name = "checkExpiredSubscriptionLock",
            lockAtLeastFor = "PT10S",
            lockAtMostFor = "PT2M"
    )
    public void checkExpiredSubscription() {
        log.debug("ShedLock: проверка просроченных платных подписок...");
        subscriptionService.processExpiredSubscriptions();
    }
}
