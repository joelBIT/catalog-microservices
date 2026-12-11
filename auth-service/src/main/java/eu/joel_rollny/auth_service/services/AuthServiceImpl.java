package eu.joel_rollny.auth_service.services;

import eu.joel_rollny.auth_service.domain.User;
import eu.joel_rollny.auth_service.domain.UserRole;
import eu.joel_rollny.auth_service.dto.CredentialsDTO;
import eu.joel_rollny.auth_service.dto.UserDTO;
import eu.joel_rollny.auth_service.events.OutboxWriter;
import eu.joel_rollny.auth_service.exceptions.BadRequestException;
import eu.joel_rollny.auth_service.exceptions.DuplicateException;
import eu.joel_rollny.auth_service.exceptions.InvalidPasswordException;
import eu.joel_rollny.auth_service.exceptions.NotFoundException;
import eu.joel_rollny.auth_service.mappers.AuthMapper;
import eu.joel_rollny.auth_service.repositories.AuthRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import static eu.joel_rollny.auth_service.utils.PasswordPolicy.requireBcryptCompatible;

@Service
public class AuthServiceImpl implements AuthService {
    private final AuthRepository authRepository;
    private final AuthMapper authMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserTokenRevoker tokenRevoker;
    private final OutboxWriter outboxWriter;
    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    public AuthServiceImpl(AuthRepository authRepository, AuthMapper authMapper, PasswordEncoder passwordEncoder, UserTokenRevoker tokenRevoker, OutboxWriter outboxWriter) {
        this.authRepository = authRepository;
        this.authMapper = authMapper;
        this.passwordEncoder = passwordEncoder;
        this.tokenRevoker = tokenRevoker;
        this.outboxWriter = outboxWriter;
    }

    @Override
    @Transactional
    public void changeEmail(String newEmail, String currentPassword, long userId) {
        String normalizedNew = newEmail.trim().toLowerCase(Locale.ROOT);

        User user = authRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        // Check the password first, before anything that reveals information about other users.
        // Otherwise, an attacker could enumerate emails by trying to change the email of a user they don't know the password for.
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new InvalidPasswordException("Current password is incorrect");
        }

        if (normalizedNew.equals(user.getEmail())) {
            return; // nothing to change, and no reason to log the user out
        }

        if (authRepository.existsByEmail(normalizedNew)) {
            throw new DuplicateException("Email already in use");
        }

        user.setEmail(normalizedNew);
        authRepository.saveAndFlush(user); // flush now so a unique-constraint race fails here, inside the transaction
        outboxWriter.emailUpdated(user);
        logger.info("Changed email for user id {}", user.getId());
    }

    @Override
    @Transactional
    public void changePassword(String currentPassword, String newPassword, long userId) {
        requireBcryptCompatible(newPassword);
        User user = authRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));

        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new InvalidPasswordException("Current password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.invalidateSessions();
        authRepository.save(user);
        tokenRevoker.revokeAllFor(String.valueOf(user.getId()));
    }

    @Override
    @Transactional
    public void changeUsername(String newUsername, long userId) {
        String normalized = newUsername.trim().toLowerCase(Locale.ROOT);

        User user = authRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));

        if (normalized.equals(user.getUsername())) {
            return; // It is the same username, so no need to change it or log the user out.
        }

        if (authRepository.existsByUsername(normalized)) {
            throw new DuplicateException("Username already in use");
        }

        user.setUsername(normalized);
        authRepository.saveAndFlush(user); // a unique-constraint race fails here, inside the transaction
        outboxWriter.usernameUpdated(user);
        logger.info("Changed username for user id {}", user.getId());
    }

    /**
     * The flow:
     * 1. signUp saves the user and, in the same transaction, OutboxWriter saves an OutboxEvent row holding the JSON message.
     * 2. The transaction commits, so either both rows exist or neither does.
     * 3. OutboxRelay wakes up every second, finds unsent rows, sends them to Kafka and marks them sent.
     * 4. In user-service, UserEventsListener receives the message and creates the user, address and profile.
     */
    @Override
    @Transactional
    public UserDTO signUp(CredentialsDTO credentials) {
        requireBcryptCompatible(credentials.password());
        String normalizedEmail = credentials.email().trim().toLowerCase(Locale.ROOT);

        if (authRepository.existsByEmail(normalizedEmail)) {
            logger.info("Email {} already in use", credentials.email());
            throw new DuplicateException("Email " + credentials.email() + " already in use");
        }

        User newUser = authRepository.saveAndFlush(createNewUser(credentials));     // flush so a unique-constraint race fails here
        outboxWriter.userCreated(newUser);

        logger.info("Created user with id: {}", newUser.getId());
        return authMapper.map(newUser);
    }

    @Override
    @Transactional
    public void setEnabled(long userId, boolean isEnabled) {
        User user = authRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        if (user.isEnabled() == isEnabled) {
            return;
        }
        user.setEnabled(isEnabled);
        if (!isEnabled) {
            user.invalidateSessions();
        }
        authRepository.save(user);
        if (!isEnabled) {
            // Refresh tokens would otherwise keep minting access tokens for up to 7 days.
            tokenRevoker.revokeAllFor(String.valueOf(userId));
        }
        logger.info("User id {} enabled={}", userId, isEnabled);
    }

    @Override
    @Transactional
    public void changeRoles(long userId, Set<String> roles) {
        String[] validated;
        try {
            validated = roles.stream()
                    .map(r -> UserRole.valueOf(r.trim().toUpperCase(Locale.ROOT)).label)
                    .distinct()
                    .toArray(String[]::new);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Unknown role");
        }
        if (validated.length == 0) {
            throw new BadRequestException("At least one role is required");
        }

        User user = authRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        if (user.getRoles().equals(Set.copyOf(Arrays.asList(validated)))) {
            return; // nothing changed
        }

        user.replaceRoles(validated);
        user.invalidateSessions();
        authRepository.saveAndFlush(user);
        outboxWriter.rolesChanged(user);                     // event and role change commit together
        tokenRevoker.revokeAllFor(String.valueOf(userId));   // old tokens still carry the old roles, so they must die
        logger.info("Changed roles for user id {}", userId);
    }

    private User createNewUser(CredentialsDTO credentials) {
        User user = new User();
        String normalizedEmail = credentials.email().trim().toLowerCase(Locale.ROOT);
        user.setEmail(normalizedEmail);
        // Not derived from the email: an email address can be changed or re-registered by someone else,
        // and the username column is unique too. The user can pick their own via PUT /username.
        user.setUsername("user-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        user.setPasswordHash(passwordEncoder.encode(credentials.password()));
        user.setRoles(UserRole.REGULAR.label);      // A user always gets REGULAR as default role. Admin can change later.
        user.setEnabled(true);

        return user;
    }

    @Override
    public UserDTO getUser(long userId) {
        return authMapper.map(authRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found")));
    }
}
