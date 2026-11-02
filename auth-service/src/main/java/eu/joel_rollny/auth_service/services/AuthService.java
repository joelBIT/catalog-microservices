package eu.joel_rollny.auth_service.services;

import eu.joel_rollny.auth_service.dto.CredentialsDTO;
import eu.joel_rollny.auth_service.dto.UserDTO;

import java.util.Set;

public interface AuthService {
    void changeEmail(String newEmail, String currentPassword, long userId);
    void changePassword(String currentPassword, String newPassword, long userId);
    void changeUsername(String newUsername, long userId);
    void setEnabled(long userId, boolean enabled);
    void changeRoles(long userId, Set<String> roles);
    UserDTO signUp(CredentialsDTO credentials);
    UserDTO getUser(long userId);
}
