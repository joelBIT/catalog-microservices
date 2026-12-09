package eu.joel_rollny.user_service.dto;

import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * A user's profile as seen by clients of user-service.
 *
 * @param id        the Profile database primary key. It is the identifier used by
 *                  {@code GET /api/v1/profiles/{profile_id}}, and {@code UpdateProfileDTO.id} refers to it when
 *                  updating. It is not a user id.
 * @param userId    the auth-service user id of the owner (the "sub" claim of the access token). On update it is
 *                  compared with the caller's token, so a user can only change their own profile. Use this one to
 *                  refer to the user.
 * @param firstName first name
 * @param lastName  last name
 * @param imageUri  URI of the profile image
 * @param phone     phone number (digits, spaces and + ( ) - only)
 * @param bio       free-text biography
 * @param birthDate date of birth, must be in the past
 */
public record ProfileDTO(
        @Positive long id,
        @Positive long userId,
        @Size(max = 100) String firstName,
        @Size(max = 100) String lastName,
        @Size(max = 200) String imageUri,
        @Size(max = 30) @Pattern(regexp = "^[+0-9 ()-]*$", message = "invalid phone number") String phone,
        @Size(max = 2000) String bio,
        @Past LocalDate birthDate
) {
}
