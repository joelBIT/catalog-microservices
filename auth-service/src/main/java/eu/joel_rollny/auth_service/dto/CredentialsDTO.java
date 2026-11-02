package eu.joel_rollny.auth_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CredentialsDTO(
        @NotBlank
        @Email
        @Size(min = 3, max = 254)
        String email,

        @NotBlank
        @Size(min = 8, max = 1024)
        String password
) {
}
