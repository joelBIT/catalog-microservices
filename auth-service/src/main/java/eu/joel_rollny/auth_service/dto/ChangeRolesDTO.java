package eu.joel_rollny.auth_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record ChangeRolesDTO(@NotEmpty @Size(max = 5) Set<@NotBlank String> roles) { }