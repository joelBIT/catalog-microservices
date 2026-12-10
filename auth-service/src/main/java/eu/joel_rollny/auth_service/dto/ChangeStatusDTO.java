package eu.joel_rollny.auth_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ChangeStatusDTO(
        @NotNull @Positive Long userId,
        @NotNull Boolean isEnabled) { }