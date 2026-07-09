package eu.joel_rollny.user_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UserDTO(
        @Positive long id,
        @Positive long userId,
        @NotBlank String email,
        @NotBlank String username,
        @NotBlank String role,
        @NotNull AddressDTO address,
        @NotNull ProfileDTO profile
        ) {
}
