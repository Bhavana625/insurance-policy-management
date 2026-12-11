package com.insurance.service.premium;

import com.insurance.model.Policy;
import com.insurance.model.PolicyType;
import org.springframework.stereotype.Component;

@Component
public class VehiclePremiumStrategy extends AbstractPremiumStrategy {

    @Override
    public PolicyType supports() { return PolicyType.VEHICLE; }

    /** Young and senior drivers pay a surcharge. */
    @Override
    protected double riskFactor(Policy policy, int age) {
        if (age < 25) return 1.4;
        if (age > 65) return 1.2;
        return 1.0;
    }
}
