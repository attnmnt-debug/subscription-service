package com.example.subscriptionservice.controller;

import com.example.subscriptionservice.dto.SubscriptionResponse;
import com.example.subscriptionservice.dto.UpdateSubscriptionRequest;
import com.example.subscriptionservice.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @GetMapping("/{login}")
    public ResponseEntity<SubscriptionResponse> getSubscription(@PathVariable String login) {
        return ResponseEntity.ok(subscriptionService.getSubscription(login));
    }

    @PutMapping("/{login}")
    public ResponseEntity<SubscriptionResponse> updateSubscription(
            @PathVariable String login,
            @Valid @RequestBody UpdateSubscriptionRequest request) {
        return ResponseEntity.ok(subscriptionService.updateSubscription(login, request));
    }
}
