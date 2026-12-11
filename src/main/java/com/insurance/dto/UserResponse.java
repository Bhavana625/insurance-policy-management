package com.insurance.dto;

import com.insurance.model.Role;
import com.insurance.model.User;

public record UserResponse(Long id, String fullName, String email, Integer age, Role role) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getAge(), u.getRole());
    }
}
