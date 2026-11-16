package eu.joel_rollny.auth_service.events;

import java.util.List;

public record RolesChangedData(long userId, List<String> roles) { }