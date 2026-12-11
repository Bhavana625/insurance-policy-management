package com.insurance.service.premium;

import com.insurance.exception.InvalidOperationException;
import com.insurance.model.Policy;
import com.insurance.model.PolicyType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class PremiumCalculator {

    private static final int MIN_AGE = 18;
    private static final int MAX_AGE = 100;

    // Spring injects every PremiumStrategy bean; we index them by policy type
    private final Map<PolicyType, PremiumStrategy> strategies = new EnumMap<>(PolicyType.class);

    public PremiumCalculator(List<PremiumStrategy> strategyList) {
        for (PremiumStrategy strategy : strategyList) {
            strategies.put(strategy.supports(), strategy);
        }
    }

    public BigDecimal calculate(Policy policy, int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new InvalidOperationException("Age must be between " + MIN_AGE + " and " + MAX_AGE);
        }
        PremiumStrategy strategy = strategies.get(policy.getType());
        if (strategy == null) {
            throw new IllegalStateException("No premium strategy for " + policy.getType());
        }
        return strategy.calculate(policy, age);
    }
}
