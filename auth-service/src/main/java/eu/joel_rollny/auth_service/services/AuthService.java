package eu.joel_rollny.auth_service.services;

import eu.joel_rollny.auth_service.dto.CredentialsDTO;
import eu.joel_rollny.auth_service.dto.UserDTO;

public interface AuthService {
    void changeEmail(String newEmail, String currentPassword, String oldEmail);
    void changePassword(String currentPassword, String newPassword, String email);
    void changeUsername(String newUsername, String email);
    UserDTO signUp(CredentialsDTO credentials);
}
