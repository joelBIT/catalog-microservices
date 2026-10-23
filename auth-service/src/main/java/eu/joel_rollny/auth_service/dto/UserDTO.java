package eu.joel_rollny.auth_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Set;

public record UserDTO(
        @Positive long id,
        @NotBlank String email,
        @NotBlank String username,
        @NotNull Set<String> roles
) {
}
