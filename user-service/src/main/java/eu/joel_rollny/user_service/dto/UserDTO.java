package eu.joel_rollny.user_service.dto;

import eu.joel_rollny.user_service.domain.Address;
import eu.joel_rollny.user_service.domain.Profile;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UserDTO(
        @Positive long id,
        @Positive long userId,
        @NotBlank String email,
        @NotBlank String username,
        @NotBlank String role,
        @NotNull Address address,
        @NotNull Profile profile
        ) {
}
