package eu.joel_rollny.auth_service.services;

import eu.joel_rollny.auth_service.domain.User;
import eu.joel_rollny.auth_service.domain.UserRole;
import eu.joel_rollny.auth_service.dto.CredentialsDTO;
import eu.joel_rollny.auth_service.dto.UserDTO;
import eu.joel_rollny.auth_service.exceptions.DuplicateException;
import eu.joel_rollny.auth_service.exceptions.NotFoundException;
import eu.joel_rollny.auth_service.exceptions.BadRequestException;
import eu.joel_rollny.auth_service.mappers.AuthMapper;
import eu.joel_rollny.auth_service.repositories.AuthRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {
    private final AuthRepository authRepository;
    private final AuthMapper authMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserTokenRevoker tokenRevoker;
    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    public AuthServiceImpl(AuthRepository authRepository, AuthMapper authMapper, PasswordEncoder passwordEncoder, UserTokenRevoker tokenRevoker) {
        this.authRepository = authRepository;
        this.authMapper = authMapper;
        this.passwordEncoder = passwordEncoder;
        this.tokenRevoker = tokenRevoker;
    }

    @Override
    @Transactional
    public void changeEmail(String newEmail, String currentPassword, String oldEmail) {
        String normalizedNew = newEmail.trim().toLowerCase(Locale.ROOT);
        String normalizedOld = oldEmail.trim().toLowerCase(Locale.ROOT);

        User user = authRepository.findByEmail(normalizedOld).orElseThrow(() -> new NotFoundException("User not found"));
        // Check the password first, before anything that reveals information about other users.
        // Otherwise, an attacker could enumerate emails by trying to change the email of a user they don't know the password for.
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        if (normalizedNew.equals(normalizedOld)) {
            return; // nothing to change, and no reason to log the user out
        }

        if (authRepository.existsByEmail(normalizedNew)) {
            throw new DuplicateException("Email already in use");
        }

        user.setEmail(normalizedNew);
        authRepository.saveAndFlush(user); // flush now so a unique-constraint race fails here, inside the transaction

        // Tokens are stored under the OLD email as principal_name, so revoke by that.
        tokenRevoker.revokeAllFor(normalizedOld);

        logger.info("Changed email for user id {}", user.getId());
        // TODO: Publish an EMAIL_UPDATED_EVENT so that the user service updates the email for the user
    }

    @Override
    @Transactional
    public void changePassword(String currentPassword, String newPassword, String email) {
        User user = authRepository.findByEmail(email.toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        authRepository.save(user);
        tokenRevoker.revokeAllFor(user.getEmail());
    }

    @Override
    public void changeUsername(String newUsername, String email) {
        logger.info("Changing username to: {} for user with email: {}", newUsername, email);

        if (newUsername.contains("@")) {
            logger.warn("Username {} contains @, which is not allowed", newUsername);
            throw new BadRequestException("Username " + newUsername + " contains @, which is not allowed");
        }

        if (authRepository.existsByUsername(newUsername)) {
            logger.warn("Username {} is already in use", newUsername);
            throw new BadRequestException("Username " + newUsername + " already in use");
        }

        // TODO: Update the username in the database for the user with the given email

        logger.info("Successfully changed username to: {} for user with email: {}", newUsername, email);
        // TODO: Publish a USERNAME_UPDATED_EVENT so that the user service updates the username for the user
    }

    @Override
    public UserDTO signUp(CredentialsDTO credentials) {
        logger.info("Creating user with email: {}", credentials.email());

        if (authRepository.existsByEmail(credentials.email().toLowerCase(Locale.ROOT))) {
            logger.info("Email {} already in use", credentials.email());
            throw new DuplicateException("Email " + credentials.email() + " already in use");
        }

        User newUser = authRepository.save(createNewUser(credentials));

        logger.info("Successfully created user with email: {}", newUser.getEmail());
        // TODO: Publish an USER_CREATED_EVENT so that the user service creates an empty profile and address for the user
        return authMapper.map(newUser);
    }

    private User createNewUser(CredentialsDTO credentials) {
        User user = new User();
        user.setEmail(credentials.email().toLowerCase(Locale.ROOT));
        user.setUsername(credentials.email()); // Set default username to be equal to the email address since it is unique and can be changed later
        user.setPasswordHash(passwordEncoder.encode(credentials.password()));
        // TODO: Check if user should have admin role or regular role
        user.setRoles(UserRole.REGULAR.label);
        user.setEnabled(true);

        return user;
    }
}
