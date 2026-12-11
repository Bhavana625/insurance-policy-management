package com.insurance.dto;

import com.insurance.model.PolicyType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PolicyRequest(
        @NotBlank(message = "Name is required") @Size(max = 100) String name,
        @NotNull(message = "Type is required") PolicyType type,
        @NotBlank(message = "Description is required") @Size(max = 500) String description,
        @NotNull @DecimalMin(value = "1.0", message = "Base premium must be positive") BigDecimal basePremium,
        @NotNull @DecimalMin(value = "1000.0", message = "Coverage must be at least 1000") BigDecimal coverageAmount,
        @NotNull @Min(1) @Max(40) Integer durationYears) { }
