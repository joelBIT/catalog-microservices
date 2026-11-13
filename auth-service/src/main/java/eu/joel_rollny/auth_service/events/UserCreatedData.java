package eu.joel_rollny.auth_service.events;

import java.util.List;

/**
 * The payload for USER_CREATED. userId is the auth-service user id, which becomes User.userId in user-service.
 * The class leaves out the password hash on purpose, because an event should carry only what consumers need.
 */
public record UserCreatedData(long userId, String email, String username, List<String> roles) { }
