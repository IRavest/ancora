package dev.iravest.gamehub.user.dto.response;

import dev.iravest.gamehub.user.entity.UserStatus;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String fullName,
        String email,
        String phone,
        UserStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}