package eu.joel_rollny.auth_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record UserDTO(
        @Positive long id,
        @NotBlank String email,
        @NotBlank String password,
        @NotBlank String username,
        @NotBlank String role
) {
}
