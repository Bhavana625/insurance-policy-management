package com.insurance.dto;

import com.insurance.model.Claim;
import com.insurance.model.ClaimStatus;
import com.insurance.model.Subscription;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ClaimResponse(Long id, String claimNumber, String policyNumber, String policyName,
                            String customerEmail, BigDecimal amount, String description,
                            ClaimStatus status, LocalDate filedDate, String remarks) {
    public static ClaimResponse from(Claim c) {
        Subscription s = c.getSubscription();
        return new ClaimResponse(c.getId(), c.getClaimNumber(), s.getPolicyNumber(),
                s.getPolicy().getName(), s.getUser().getEmail(), c.getAmount(),
                c.getDescription(), c.getStatus(), c.getFiledDate(), c.getRemarks());
    }
}
