package com.insurance.service.premium;

import com.insurance.model.Policy;
import com.insurance.model.PolicyType;
import org.springframework.stereotype.Component;

@Component
public class LifePremiumStrategy extends AbstractPremiumStrategy {

    @Override
    public PolicyType supports() { return PolicyType.LIFE; }

    /** +3% for every year above 18, +1% for every year of cover. */
    @Override
    protected double riskFactor(Policy policy, int age) {
        return 1.0 + (age - 18) * 0.03 + policy.getDurationYears() * 0.01;
    }
}
