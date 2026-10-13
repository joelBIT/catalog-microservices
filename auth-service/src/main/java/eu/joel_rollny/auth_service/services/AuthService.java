package eu.joel_rollny.auth_service.services;

import eu.joel_rollny.auth_service.dto.CredentialsDTO;
import eu.joel_rollny.auth_service.dto.UserDTO;
import org.apache.coyote.BadRequestException;

public interface AuthService {
    void changeEmail(String newEmail, long userId) throws BadRequestException;
    void changePassword(String hashedPassword, long userId);
    void changeUsername(String newUsername, long userId) throws BadRequestException;
    UserDTO signIn(CredentialsDTO credentials) throws BadRequestException;
    UserDTO signUp(CredentialsDTO credentials) throws BadRequestException;
}
