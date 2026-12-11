package com.insurance.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ClaimRequest(
        @NotNull(message = "Choose a policy") Long subscriptionId,
        @NotNull @DecimalMin(value = "1.0", message = "Amount must be positive") BigDecimal amount,
        @NotBlank(message = "Describe what happened") @Size(max = 500) String description) { }
