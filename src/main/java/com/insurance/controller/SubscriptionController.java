package com.insurance.controller;

import com.insurance.dto.PurchaseRequest;
import com.insurance.dto.QuoteResponse;
import com.insurance.dto.SubscriptionResponse;
import com.insurance.service.SubscriptionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/** A customer's own policies. */
@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping("/quote/{policyId}")
    public QuoteResponse quote(@PathVariable Long policyId, Principal principal) {
        return subscriptionService.quote(principal.getName(), policyId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionResponse purchase(@Valid @RequestBody PurchaseRequest request, Principal principal) {
        return subscriptionService.purchase(principal.getName(), request);
    }

    @GetMapping
    public List<SubscriptionResponse> mySubscriptions(Principal principal) {
        return subscriptionService.mySubscriptions(principal.getName());
    }
}
