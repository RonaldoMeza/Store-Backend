package com.store.features.auth.dto;

import com.store.features.users.entity.User;

import java.util.UUID;

public record LoginResponse(
        UUID id,
        String email,
        String name,
        String photoUrl,
        User.UserRole role,
        User.UserStatus status
) {
    public static LoginResponse from(User user) {
        return new LoginResponse(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getPhotoUrl(),
                user.getRole(),
                user.getStatus()
        );
    }
}
