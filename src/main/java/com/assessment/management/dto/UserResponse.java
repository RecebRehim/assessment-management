package com.assessment.management.dto;

import com.assessment.management.entity.User;
import com.assessment.management.enums.Role;

public record UserResponse(
        Long id,
        String name,
        String email,
        Role role
) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
