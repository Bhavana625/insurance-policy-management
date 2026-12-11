package com.insurance.dto;

import com.insurance.model.PolicyType;
import com.insurance.model.Subscription;
import com.insurance.model.SubscriptionStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SubscriptionResponse(Long id, String policyNumber, Long policyId, String policyName,
                                   PolicyType policyType, BigDecimal premium, BigDecimal coverageAmount,
                                   LocalDate startDate, LocalDate endDate, SubscriptionStatus status) {
    public static SubscriptionResponse from(Subscription s) {
        return new SubscriptionResponse(s.getId(), s.getPolicyNumber(), s.getPolicy().getId(),
                s.getPolicy().getName(), s.getPolicy().getType(), s.getPremium(),
                s.getPolicy().getCoverageAmount(), s.getStartDate(), s.getEndDate(), s.getStatus());
    }
}
