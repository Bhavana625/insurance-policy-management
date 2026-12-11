package com.insurance.service.premium;

import com.insurance.model.Policy;
import com.insurance.model.PolicyType;
import org.springframework.stereotype.Component;

@Component
public class HealthPremiumStrategy extends AbstractPremiumStrategy {

    @Override
    public PolicyType supports() { return PolicyType.HEALTH; }

    @Override
    protected double riskFactor(Policy policy, int age) {
        if (age < 30) return 1.0;
        if (age < 45) return 1.25;
        if (age < 60) return 1.6;
        return 2.2;
    }
}
