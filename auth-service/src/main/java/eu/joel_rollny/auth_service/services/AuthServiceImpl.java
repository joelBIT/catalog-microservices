package eu.joel_rollny.auth_service.services;

import eu.joel_rollny.auth_service.domain.User;
import eu.joel_rollny.auth_service.domain.UserRole;
import eu.joel_rollny.auth_service.dto.CredentialsDTO;
import eu.joel_rollny.auth_service.dto.UserDTO;
import eu.joel_rollny.auth_service.exceptions.NotFoundException;
import eu.joel_rollny.auth_service.mappers.AuthMapper;
import eu.joel_rollny.auth_service.repositories.AuthRepository;
import org.apache.coyote.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {
    private final AuthRepository authRepository;
    private final AuthMapper authMapper;
    private final PasswordEncoder passwordEncoder;
    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    public AuthServiceImpl(AuthRepository authRepository, AuthMapper authMapper, PasswordEncoder passwordEncoder) {
        this.authRepository = authRepository;
        this.authMapper = authMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void changeEmail(String newEmail, String oldEmail) throws BadRequestException {
        logger.info("Changing to new email: {} for user with email: {}", newEmail, oldEmail);

        if (authRepository.existsByEmail(newEmail.toLowerCase(Locale.ROOT))) {
            logger.warn("Email {} is already in use", newEmail);
            throw new BadRequestException("Email " + newEmail + " already in use");
        }

        logger.info("Successfully changed email to: {} for user with old email: {}", newEmail, oldEmail);
        // TODO: Publish an EMAIL_UPDATED_EVENT so that the user service updates the email for the user
    }

    @Override
    public synchronized void changePassword(String password, String email) {
        logger.info("Changing password for user with email: {}", email);

        User user = authRepository.findByEmail(email.toLowerCase(Locale.ROOT))
                .orElseThrow(() -> {
                    logger.warn("User with email {} not found when trying to update password", email);
                    return new NotFoundException("User with email " + email + " not found");
                });
        user.setPasswordHash(passwordEncoder.encode(password));
        authRepository.save(user);

        logger.info("Successfully changed password for user with email: {}", email);
    }

    @Override
    public synchronized void changeUsername(String newUsername, String email) throws BadRequestException {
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
    public UserDTO signIn(CredentialsDTO credentials) throws BadRequestException {
        logger.info("Signing in with email: {}", credentials.email());

        User user = authRepository.findByEmail(credentials.email().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> {
                    logger.warn("Email {} does not exist", credentials.email());
                    return new BadRequestException("Invalid credentials");
                });

        // TODO: Check if the user is enabled, return bad request if false

        if (!passwordEncoder.matches(credentials.password(), user.getPasswordHash())) {
            throw new BadRequestException("Invalid credentials");
        }

        logger.info("Successfully signed in with email: {}", credentials.email());
        return authMapper.map(user);
    }

    @Override
    public UserDTO signUp(CredentialsDTO credentials) throws BadRequestException {
        logger.info("Creating user with email: {}", credentials.email());

        if (authRepository.existsByEmail(credentials.email().toLowerCase(Locale.ROOT))) {
            logger.info("Email {} already in use", credentials.email());
            throw new BadRequestException("Email " + credentials.email() + " already in use");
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
