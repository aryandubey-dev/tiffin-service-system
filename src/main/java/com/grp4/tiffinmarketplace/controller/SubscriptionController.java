package com.grp4.tiffinmarketplace.controller;

import com.grp4.tiffinmarketplace.dto.SubscriptionDTO;
import com.grp4.tiffinmarketplace.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    // Anita picks Mon-Fri for the next 30 days instead of ordering daily
    @PostMapping
    public ResponseEntity<SubscriptionDTO.Response> create(@Valid @RequestBody SubscriptionDTO.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(subscriptionService.create(request));
    }

    @GetMapping("/customers/{customerId}")
    public ResponseEntity<List<SubscriptionDTO.Response>> getForCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(subscriptionService.getForCustomer(customerId));
    }

    // Feeds the "Sneha - Subscription Meal" line on Priya's dashboard
    @GetMapping("/cooks/{cookId}")
    public ResponseEntity<List<SubscriptionDTO.Response>> getForCook(@PathVariable Long cookId) {
        return ResponseEntity.ok(subscriptionService.getForCook(cookId));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<SubscriptionDTO.Response> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(subscriptionService.cancel(id));
    }
}
