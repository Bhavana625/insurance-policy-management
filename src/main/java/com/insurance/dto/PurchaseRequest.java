package com.insurance.dto;

import jakarta.validation.constraints.NotNull;

public record PurchaseRequest(@NotNull(message = "Policy id is required") Long policyId) { }
