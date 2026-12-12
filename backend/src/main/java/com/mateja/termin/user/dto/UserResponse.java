package com.mateja.termin.user.dto;

import com.mateja.termin.user.Role;
import com.mateja.termin.user.User;

import java.time.Instant;

public record UserResponse(
        Long id,
        String email,
        String name,
        Role role,
        Instant createdAt
) {
    public static UserResponse from (User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
