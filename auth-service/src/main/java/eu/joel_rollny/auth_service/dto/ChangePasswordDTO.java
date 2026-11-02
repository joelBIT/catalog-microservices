package eu.joel_rollny.auth_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordDTO(@NotBlank @Size(min = 8, max = 1024) String newPassword,
                                @NotBlank @Size(min = 8, max = 1024) String currentPassword) { }
