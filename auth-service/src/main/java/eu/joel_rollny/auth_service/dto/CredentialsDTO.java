package eu.joel_rollny.auth_service.dto;

import jakarta.validation.constraints.NotBlank;

public record CredentialsDTO(
        @NotBlank String email,
        @NotBlank String password
) {
}
