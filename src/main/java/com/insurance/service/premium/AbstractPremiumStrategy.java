package com.insurance.service.premium;

import com.insurance.model.Policy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Template method: premium = base premium x risk factor, rounded to 2 decimals.
 * Subclasses only decide the risk factor.
 */
public abstract class AbstractPremiumStrategy implements PremiumStrategy {

    @Override
    public final BigDecimal calculate(Policy policy, int age) {
        BigDecimal factor = BigDecimal.valueOf(riskFactor(policy, age));
        return policy.getBasePremium().multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    protected abstract double riskFactor(Policy policy, int age);
}
