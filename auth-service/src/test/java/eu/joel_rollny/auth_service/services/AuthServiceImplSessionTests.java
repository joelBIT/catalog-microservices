package eu.joel_rollny.auth_service.services;

import eu.joel_rollny.auth_service.domain.User;
import eu.joel_rollny.auth_service.domain.UserRole;
import eu.joel_rollny.auth_service.events.OutboxWriter;
import eu.joel_rollny.auth_service.exceptions.BadRequestException;
import eu.joel_rollny.auth_service.exceptions.InvalidPasswordException;
import eu.joel_rollny.auth_service.mappers.AuthMapper;
import eu.joel_rollny.auth_service.repositories.AuthRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Checks which operations end existing browser sessions, by looking at User.securityVersion.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplSessionTests {

    @Mock
    private AuthRepository authRepository;
    @Mock
    private AuthMapper authMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private UserTokenRevoker tokenRevoker;
    @Mock
    private OutboxWriter outboxWriter;

    private AuthServiceImpl authService;
    private User user;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(authRepository, authMapper, passwordEncoder, tokenRevoker, outboxWriter);

        user = new User();
        user.setId(5L);
        user.setEmail("alice@example.com");
        user.setUsername("alice");
        user.setPasswordHash("old-hash");
        user.setRoles(UserRole.REGULAR.label);
        user.setEnabled(true);
    }

    private void userExists() {
        when(authRepository.findById(5L)).thenReturn(Optional.of(user));
    }

    // ---- operations that must end sessions ----

    @Test
    void changePasswordEndsSessions() {
        userExists();
        when(passwordEncoder.matches("old-password", "old-hash")).thenReturn(true);
        when(passwordEncoder.encode("new-password")).thenReturn("new-hash");

        authService.changePassword("old-password", "new-password", 5L);

        assertEquals(1, user.getSecurityVersion());
        assertEquals("new-hash", user.getPasswordHash());
        verify(tokenRevoker).revokeAllFor("5");
    }

    @Test
    void disablingAUserEndsSessions() {
        userExists();

        authService.setEnabled(5L, false);

        assertEquals(1, user.getSecurityVersion());
        assertFalse(user.isEnabled());
        verify(tokenRevoker).revokeAllFor("5");
    }

    @Test
    void changingRolesEndsSessions() {
        userExists();

        authService.changeRoles(5L, Set.of("admin"));

        assertEquals(1, user.getSecurityVersion());
        assertEquals(Set.of("ADMIN"), user.getRoles());
        verify(outboxWriter).rolesChanged(user);
        verify(tokenRevoker).revokeAllFor("5");
    }

    // ---- operations that must leave sessions alone ----

    @Test
    void wrongCurrentPasswordChangesNothing() {
        userExists();
        when(passwordEncoder.matches("wrong", "old-hash")).thenReturn(false);

        assertThrows(InvalidPasswordException.class, () -> authService.changePassword("wrong", "new-password", 5L));

        assertEquals(0, user.getSecurityVersion());
        assertEquals("old-hash", user.getPasswordHash());
        verifyNoInteractions(tokenRevoker);
    }

    @Test
    void enablingADisabledUserDoesNotBumpTheVersionAgain() {
        user.setEnabled(false);
        userExists();

        authService.setEnabled(5L, true);

        assertEquals(0, user.getSecurityVersion());
        assertTrue(user.isEnabled());
        verifyNoInteractions(tokenRevoker);
    }

    @Test
    void settingTheSameEnabledStateIsANoOp() {
        userExists();

        authService.setEnabled(5L, true);

        assertEquals(0, user.getSecurityVersion());
        verify(authRepository, never()).save(any());
        verifyNoInteractions(tokenRevoker);
    }

    @Test
    void changingToTheSameRolesIsANoOp() {
        userExists();

        authService.changeRoles(5L, Set.of("regular"));

        assertEquals(0, user.getSecurityVersion());
        verifyNoInteractions(outboxWriter, tokenRevoker);
    }

    @Test
    void unknownRoleChangesNothing() {
        assertThrows(BadRequestException.class, () -> authService.changeRoles(5L, Set.of("superuser")));

        assertEquals(0, user.getSecurityVersion());
        verifyNoInteractions(authRepository, outboxWriter, tokenRevoker);
    }

    @Test
    void changingTheEmailDoesNotEndSessions() {
        userExists();
        when(passwordEncoder.matches("password-1", "old-hash")).thenReturn(true);

        authService.changeEmail("bob@example.com", "password-1", 5L);

        assertEquals(0, user.getSecurityVersion());
        assertEquals("bob@example.com", user.getEmail());
        verify(outboxWriter).emailUpdated(user);
        verifyNoInteractions(tokenRevoker);
    }

    @Test
    void changingTheUsernameDoesNotEndSessions() {
        userExists();

        authService.changeUsername("alice2", 5L);

        assertEquals(0, user.getSecurityVersion());
        assertEquals("alice2", user.getUsername());
        verify(outboxWriter).usernameUpdated(user);
        verifyNoInteractions(tokenRevoker);
    }
}
