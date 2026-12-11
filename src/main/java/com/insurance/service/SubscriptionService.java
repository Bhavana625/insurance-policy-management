package com.insurance.service;

import com.insurance.dto.PurchaseRequest;
import com.insurance.dto.QuoteResponse;
import com.insurance.dto.SubscriptionResponse;
import com.insurance.exception.DuplicateResourceException;
import com.insurance.model.Policy;
import com.insurance.model.Subscription;
import com.insurance.model.SubscriptionStatus;
import com.insurance.model.User;
import com.insurance.repository.SubscriptionRepository;
import com.insurance.service.premium.PremiumCalculator;
import com.insurance.util.NumberGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final PolicyService policyService;
    private final UserService userService;
    private final PremiumCalculator premiumCalculator;

    public SubscriptionService(SubscriptionRepository subscriptionRepository, PolicyService policyService,
                               UserService userService, PremiumCalculator premiumCalculator) {
        this.subscriptionRepository = subscriptionRepository;
        this.policyService = policyService;
        this.userService = userService;
        this.premiumCalculator = premiumCalculator;
    }

    @Transactional(readOnly = true)
    public QuoteResponse quote(String email, Long policyId) {
        User user = userService.findByEmail(email);
        Policy policy = policyService.findActivePolicy(policyId);
        BigDecimal premium = premiumCalculator.calculate(policy, user.getAge());
        return new QuoteResponse(policy.getId(), policy.getName(), user.getAge(), premium);
    }

    @Transactional
    public SubscriptionResponse purchase(String email, PurchaseRequest request) {
        User user = userService.findByEmail(email);
        Policy policy = policyService.findActivePolicy(request.policyId());

        if (subscriptionRepository.existsByUserIdAndPolicyIdAndStatus(
                user.getId(), policy.getId(), SubscriptionStatus.ACTIVE)) {
            throw new DuplicateResourceException("You already have an active " + policy.getName() + " policy");
        }

        BigDecimal premium = premiumCalculator.calculate(policy, user.getAge());
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusYears(policy.getDurationYears()).minusDays(1);
        Subscription subscription = new Subscription(user, policy, NumberGenerator.next("POL"), premium, start, end);
        return SubscriptionResponse.from(subscriptionRepository.save(subscription));
    }

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> mySubscriptions(String email) {
        User user = userService.findByEmail(email);
        return subscriptionRepository.findByUserIdOrderByStartDateDescIdDesc(user.getId())
                .stream().map(SubscriptionResponse::from).toList();
    }
}
