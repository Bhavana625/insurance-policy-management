package com.insurance.service.premium;

import com.insurance.model.Policy;
import com.insurance.model.PolicyType;

import java.math.BigDecimal;

/** Each policy type prices risk differently (Strategy pattern). */
public interface PremiumStrategy {
    PolicyType supports();
    BigDecimal calculate(Policy policy, int age);
}
