package dev.iravest.gamehub.user.dto.request;

import dev.iravest.gamehub.user.entity.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(
        @NotNull(message = "Status is required")
        UserStatus status
) {
}