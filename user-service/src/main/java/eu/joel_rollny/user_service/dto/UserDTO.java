package eu.joel_rollny.user_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * A user as seen by clients of user-service.
 *
 * @param id       the user-service database primary key of this record. It is internal to user-service and is
 *                 NOT used to look users up: the endpoints under /api/v1/users take {@code userId}, and other
 *                 services never see this value. Do not store it or send it to another service.
 * @param userId   the auth-service user id. This is the identifier shared by all services: it is the "sub"
 *                 claim of the access token, the id in auth-service events, {@code Review.reviewerId} and
 *                 {@code Favourite.userId}. Use this one to refer to a user.
 * @param email    kept in sync from auth-service through EMAIL_UPDATED events
 * @param username kept in sync from auth-service through USERNAME_UPDATED events
 * @param role     comma-separated roles, kept in sync from auth-service through ROLES_CHANGED events
 * @param address  the user's address (has its own {@code id}, the Address primary key)
 * @param profile  the user's profile (has its own {@code id}, the Profile primary key)
 */
public record UserDTO(
        @Positive long id,
        @Positive long userId,
        @NotBlank String email,
        @NotBlank String username,
        @NotBlank String role,
        @NotNull AddressDTO address,
        @NotNull ProfileDTO profile
) {
}
