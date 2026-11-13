package eu.joel_rollny.auth_service.dto;

import java.util.Set;

public record ChangeRolesDTO(long userId, Set<String> roles) { }
