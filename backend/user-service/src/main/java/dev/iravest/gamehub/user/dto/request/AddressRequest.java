package dev.iravest.gamehub.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddressRequest(
        @NotBlank(message = "Street is required")
        @Size(max = 150, message = "Street must be at most 150 characters")
        String street,

        @NotBlank(message = "Street number is required")
        @Size(max = 20, message = "Street number must be at most 20 characters")
        String streetNumber,

        @NotBlank(message = "Commune is required")
        @Size(max = 100, message = "Commune must be at most 100 characters")
        String commune,

        @NotBlank(message = "City is required")
        @Size(max = 100, message = "City must be at most 100 characters")
        String city,

        @NotBlank(message = "Region is required")
        @Size(max = 100, message = "Region must be at most 100 characters")
        String region,

        boolean isDefault
) {
}