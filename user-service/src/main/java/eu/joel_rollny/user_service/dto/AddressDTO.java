package eu.joel_rollny.user_service.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AddressDTO(
        @Positive long id,
        @Positive long userId,
        @Size(max = 200) String street,
        @Size(max = 20) String zipCode,
        @Size(max = 100) String city,
        @Size(max = 100) String country
) {
}
