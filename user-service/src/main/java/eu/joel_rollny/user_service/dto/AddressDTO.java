package eu.joel_rollny.user_service.dto;

import jakarta.validation.constraints.Positive;

public record AddressDTO(
        @Positive long id,
        @Positive long userId,
        String street,
        String zipCode,
        String city,
        String country
) {
}
