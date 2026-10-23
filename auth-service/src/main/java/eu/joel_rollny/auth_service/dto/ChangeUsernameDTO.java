package eu.joel_rollny.auth_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChangeUsernameDTO(@NotBlank
                                @Size(min = 3, max = 50)
                                @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "may only contain letters, digits, '@', '.', '_' and '-'")
                                String username) { }
