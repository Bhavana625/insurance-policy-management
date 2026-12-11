package com.insurance.dto;

import java.math.BigDecimal;

public record QuoteResponse(Long policyId, String policyName, Integer age, BigDecimal premium) { }
