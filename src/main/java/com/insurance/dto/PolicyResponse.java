package com.insurance.dto;

import com.insurance.model.Policy;
import com.insurance.model.PolicyType;

import java.math.BigDecimal;

public record PolicyResponse(Long id, String name, PolicyType type, String description,
                             BigDecimal basePremium, BigDecimal coverageAmount,
                             Integer durationYears, boolean active) {
    public static PolicyResponse from(Policy p) {
        return new PolicyResponse(p.getId(), p.getName(), p.getType(), p.getDescription(),
                p.getBasePremium(), p.getCoverageAmount(), p.getDurationYears(), p.isActive());
    }
}
