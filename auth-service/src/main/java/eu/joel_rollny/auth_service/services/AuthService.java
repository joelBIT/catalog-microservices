package eu.joel_rollny.auth_service.services;

import eu.joel_rollny.auth_service.dto.CredentialsDTO;
import eu.joel_rollny.auth_service.dto.UserDTO;
import org.apache.coyote.BadRequestException;

public interface AuthService {
    void changeEmail(String newEmail, String oldEmail);
    void changePassword(String password, String email);
    void changeUsername(String newUsername, String email);
    UserDTO signIn(CredentialsDTO credentials);
    UserDTO signUp(CredentialsDTO credentials);
}
