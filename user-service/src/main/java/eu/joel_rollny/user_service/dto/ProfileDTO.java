package eu.joel_rollny.user_service.dto;

import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record ProfileDTO(
        @Positive long id,
        @Positive long userId,
        String firstName,
        String lastName,
        String imageUri,
        String phone,
        String bio,
        LocalDate birthDate
) {
}
