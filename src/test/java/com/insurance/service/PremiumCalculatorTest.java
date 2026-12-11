package com.insurance.service;

import com.insurance.exception.InvalidOperationException;
import com.insurance.model.Policy;
import com.insurance.model.PolicyType;
import com.insurance.service.premium.HealthPremiumStrategy;
import com.insurance.service.premium.LifePremiumStrategy;
import com.insurance.service.premium.PremiumCalculator;
import com.insurance.service.premium.VehiclePremiumStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Pure unit test: no Spring, no database. */
class PremiumCalculatorTest {

    private final PremiumCalculator calculator = new PremiumCalculator(List.of(
            new HealthPremiumStrategy(), new LifePremiumStrategy(), new VehiclePremiumStrategy()));

    private Policy policy(PolicyType type) {
        return new Policy("Test", type, "test policy", new BigDecimal("1000.00"), new BigDecimal("100000"), 10);
    }

    @ParameterizedTest(name = "health premium at age {0} is {1}")
    @CsvSource({"25, 1000.00", "35, 1250.00", "50, 1600.00", "65, 2200.00"})
    void healthPremiumIncreasesWithAge(int age, String expected) {
        assertEquals(new BigDecimal(expected), calculator.calculate(policy(PolicyType.HEALTH), age));
    }

    @Test
    void lifePremiumDependsOnAgeAndDuration() {
        // 1 + (30 - 18) * 0.03 + 10 * 0.01 = 1.46
        assertEquals(new BigDecimal("1460.00"), calculator.calculate(policy(PolicyType.LIFE), 30));
    }

    @Test
    void vehiclePremiumHasYoungDriverSurcharge() {
        assertEquals(new BigDecimal("1400.00"), calculator.calculate(policy(PolicyType.VEHICLE), 22));
        assertEquals(new BigDecimal("1000.00"), calculator.calculate(policy(PolicyType.VEHICLE), 30));
    }

    @Test
    void rejectsAgeBelow18() {
        assertThrows(InvalidOperationException.class,
                () -> calculator.calculate(policy(PolicyType.HEALTH), 15));
    }
}
