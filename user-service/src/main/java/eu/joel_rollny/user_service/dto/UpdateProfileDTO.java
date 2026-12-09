package eu.joel_rollny.user_service.dto;

import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * The fields a user may change in their own profile, sent with {@code PUT /api/v1/profiles}.
 *
 * @param id        the Profile database primary key (the same value as {@code ProfileDTO.id}). It selects the
 *                  profile to update. It is not a user id. The service checks that the stored owner of this
 *                  profile matches the caller's token, so a user can only update their own profile.
 * @param firstName first name
 * @param lastName  last name
 * @param imageUri  URI of the profile image
 * @param phone     phone number (digits, spaces and + ( ) - only)
 * @param bio       free-text biography
 * @param birthDate date of birth, must be in the past
 */
public record UpdateProfileDTO(
        @Positive long id,
        @Size(max = 100) String firstName,
        @Size(max = 100) String lastName,
        @Size(max = 200) String imageUri,
        @Size(max = 30) @Pattern(regexp = "^[+0-9 ()-]*$", message = "invalid phone number") String phone,
        @Size(max = 2000) String bio,
        @Past LocalDate birthDate
) {
}
