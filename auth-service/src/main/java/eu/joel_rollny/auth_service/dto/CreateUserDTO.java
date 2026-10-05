package eu.joel_rollny.auth_service.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateUserDTO {
    @NotBlank String email;
    @NotBlank String password;
}
