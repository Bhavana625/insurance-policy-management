package com.insurance.dto;

import com.insurance.model.ClaimStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClaimDecisionRequest(@NotNull(message = "Status is required") ClaimStatus status,
                                   @Size(max = 500) String remarks) { }
