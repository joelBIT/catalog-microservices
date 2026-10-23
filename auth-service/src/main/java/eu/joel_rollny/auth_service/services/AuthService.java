package eu.joel_rollny.auth_service.services;

import eu.joel_rollny.auth_service.dto.CredentialsDTO;
import eu.joel_rollny.auth_service.dto.UserDTO;
import org.apache.coyote.BadRequestException;

public interface AuthService {
    void changeEmail(String newEmail, String oldEmail) throws BadRequestException;
    void changePassword(String hashedPassword, String email);
    void changeUsername(String newUsername, String email) throws BadRequestException;
    UserDTO signIn(CredentialsDTO credentials) throws BadRequestException;
    UserDTO signUp(CredentialsDTO credentials) throws BadRequestException;
}
