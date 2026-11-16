package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.domain.User;
import eu.joel_rollny.user_service.events.EmailUpdatedEvent.EmailUpdatedData;
import eu.joel_rollny.user_service.events.RolesChangedEvent;
import eu.joel_rollny.user_service.events.UsernameUpdatedEvent;
import eu.joel_rollny.user_service.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import eu.joel_rollny.user_service.events.UsernameUpdatedEvent.UsernameUpdatedData;

import java.util.stream.Collectors;

import static eu.joel_rollny.user_service.utils.ServiceUtils.*;

/**
 * Applies changes made in auth-service to the data user-service keeps. It’s the consumer-side counterpart of the events.
 * Auth-service owns the account data (email, username, whether the account exists).
 * User-service keeps its own copy of some of it in the User table, so it can serve user data without
 * calling Auth-service on every request.
 */
@Service
public class UserSyncService {
    private static final Logger logger = LoggerFactory.getLogger(UserSyncService.class);
    private final UserRepository userRepository;

    public UserSyncService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Idempotent: setting the same email twice changes nothing. */
    @Transactional
    public void updateEmail(EmailUpdatedData data) {
        User user = findUser(data.userId(), EMAIL_UPDATED_EVENT);
        user.setEmail(data.email()); // a managed entity: the change is written when the transaction commits
        logger.info("Updated email for auth user {}", data.userId());
    }

    /** Idempotent: the full role set replaces the old one, so applying the same event twice changes nothing. */
    @Transactional
    public void updateRoles(RolesChangedEvent.RolesChangedData data) {
        User user = findUser(data.userId(), ROLES_CHANGED_EVENT);
        user.setRole(data.roles().stream().sorted().collect(Collectors.joining(",")));
        logger.info("Updated roles for auth user {}", data.userId());
    }

    @Transactional
    public void updateUsername(UsernameUpdatedData data) {
        User user = findUser(data.userId(), USERNAME_UPDATED_EVENT);
        user.setUsername(data.username());
        logger.info("Updated username for auth user {}", data.userId());
    }

    private User findUser(long userId, String eventType) {
        // Not IllegalArgumentException, so it is retried 3 times and then lands in the DLT where someone can see it.
        return userRepository.findByUserId(userId).orElseThrow(() -> new IllegalStateException("No user " + userId + " for " + eventType));
    }
}