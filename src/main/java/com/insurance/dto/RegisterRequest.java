package com.insurance.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank(message = "Full name is required") @Size(max = 100) String fullName,
        @NotBlank(message = "Email is required") @Email(message = "Enter a valid email") String email,
        @NotBlank @Size(min = 6, max = 64, message = "Password must be 6 to 64 characters") String password,
        @NotNull(message = "Age is required") @Min(value = 18, message = "You must be at least 18")
        @Max(value = 100, message = "Age must be 100 or less") Integer age) { }
