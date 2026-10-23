package eu.joel_rollny.auth_service.dto;

/**
 * DTO for authentication response.
 *
 * @param id       the unique identifier of the user
 * @param username the username of the user
 */
public record AuthResponseDTO(Long id, String username) { }

