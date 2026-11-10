package eu.joel_rollny.user_service.dto;

import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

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
