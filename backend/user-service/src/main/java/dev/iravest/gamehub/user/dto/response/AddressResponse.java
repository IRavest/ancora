package dev.iravest.gamehub.user.dto.response;

import java.time.Instant;
import java.util.UUID;

public record AddressResponse(
        UUID id,
        String street,
        String streetNumber,
        String commune,
        String city,
        String region,
        boolean isDefault,
        Instant createdAt,
        Instant updatedAt
) {
}