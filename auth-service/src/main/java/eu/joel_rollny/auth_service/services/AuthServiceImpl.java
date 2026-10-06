package eu.joel_rollny.auth_service.services;

import eu.joel_rollny.auth_service.domain.User;
import eu.joel_rollny.auth_service.dto.CredentialsDTO;
import eu.joel_rollny.auth_service.dto.UserDTO;
import eu.joel_rollny.auth_service.exceptions.NotFoundException;
import eu.joel_rollny.auth_service.mappers.AuthMapper;
import eu.joel_rollny.auth_service.repositories.AuthRepository;
import org.apache.coyote.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    private final AuthRepository authRepository;
    private final AuthMapper authMapper;
    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    public AuthServiceImpl(AuthRepository authRepository, AuthMapper authMapper) {
        this.authRepository = authRepository;
        this.authMapper = authMapper;
    }

    @Override
    public void changeEmail(String newEmail, long userId) throws BadRequestException {
        logger.info("Changing to new email: {} for user with id: {}", newEmail, userId);

        if (!authRepository.existsByEmail(newEmail)) {
            logger.warn("Email {} is already in use", newEmail);
            throw new BadRequestException("User with email " + newEmail + " already exist");
        }

        logger.info("Successfully changed email to: {} for user with id: {}", newEmail, userId);
        // TODO: Publish an EMAIL_UPDATED_EVENT so that the user service updates the email for the user
    }

    @Override
    public void changePassword(String hashedPassword, long userId) {
        logger.info("Changing password for user with id: {}", userId);

        if (!authRepository.existsById(userId)) {
            logger.warn("User with id {} not found when trying to update password", userId);
            throw new NotFoundException("User with id " + userId + " not found");
        }

        logger.info("Successfully changed password for user with id: {}", userId);
    }

    @Override
    public UserDTO signIn(CredentialsDTO credentials) {
        logger.info("Signing in with email: {}", credentials.email());

        if (!authRepository.existsByEmail(credentials.email())) {
            logger.warn("Email {} does not exist", credentials.email());
            throw new NotFoundException("Email " + credentials.email() + " does not exist");
        }

        // TODO: Hash the password before comparing it with the password stored for the supplied email

        logger.info("Successfully signed in with email: {}", credentials.email());
        return null;
    }

    @Override
    public UserDTO signUp(CredentialsDTO credentials) throws BadRequestException {
        logger.info("Creating user with email: {}", credentials.email());

        if (!authRepository.existsByEmail(credentials.email())) {
            logger.info("Email {} already in use", credentials.email());
            throw new BadRequestException("Email " + credentials.email() + " already in use");
        }
        User user = new User();
        user.setEmail(credentials.email());
        // TODO: Hash password
        // user.setPassword(hashedPassword);
        // TODO: Check if user should have admin role or regular role
        // user.setRole(UserRole.REGULAR.label);
        User newUser = authRepository.save(user);

        logger.info("Successfully created user with email: {}", newUser.getEmail());
        // TODO: Publish an USER_CREATED_EVENT so that the user service creates an empty profile and address for the user
        return authMapper.map(newUser);
    }
}
