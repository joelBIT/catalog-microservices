package eu.joel_rollny.auth_service.services;

import eu.joel_rollny.auth_service.domain.User;
import eu.joel_rollny.auth_service.exceptions.DuplicateException;
import eu.joel_rollny.auth_service.exceptions.NotFoundException;
import eu.joel_rollny.auth_service.mappers.AuthMapper;
import eu.joel_rollny.auth_service.repositories.AuthRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTests {
    private static final String EMAIL = "alice@example.com";

    @Mock
    AuthRepository authRepository;

    @Mock
    AuthMapper authMapper;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    UserTokenRevoker tokenRevoker;

    @InjectMocks
    AuthServiceImpl service;

    private static User user(String email, String username, String passwordHash) {
        User u = new User();
        u.setId(1L);
        u.setEmail(email);
        u.setUsername(username);
        u.setPasswordHash(passwordHash);
        return u;
    }

    @Test
    void changePassword_storesNewHash_andRevokesAllTokens() {
        User user = user(EMAIL, "alice", "oldHash");
        when(authRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("old-password", "oldHash")).thenReturn(true);
        when(passwordEncoder.encode("new-password")).thenReturn("newHash");

        service.changePassword("old-password", "new-password", EMAIL);

        assertThat(user.getPasswordHash()).isEqualTo("newHash");
        verify(authRepository).save(user);
        verify(tokenRevoker).revokeAllFor(EMAIL);
    }

    @Test
    void changePassword_normalizesTheSubjectBeforeLookup() {
        User user = user(EMAIL, "alice", "oldHash");
        when(authRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("old-password", "oldHash")).thenReturn(true);
        when(passwordEncoder.encode("new-password")).thenReturn("newHash");

        service.changePassword("old-password", "new-password", "Alice@Example.COM");

        verify(authRepository).save(user);
    }

    @Test
    void changePassword_rejectsWrongCurrentPassword_andChangesNothing() {
        User user = user(EMAIL, "alice", "oldHash");
        when(authRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "oldHash")).thenReturn(false);

        assertThatThrownBy(() -> service.changePassword("wrong", "new-password", EMAIL))
                .isInstanceOf(BadCredentialsException.class);

        assertThat(user.getPasswordHash()).isEqualTo("oldHash");
        verify(authRepository, never()).save(any());
        verifyNoInteractions(tokenRevoker);
    }

    @Test
    void changePassword_throwsNotFound_forUnknownUser() {
        when(authRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.changePassword("old-password", "new-password", EMAIL))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(tokenRevoker);
    }


    @Test
    void changeEmail_savesNormalizedEmail_andRevokesTokensIssuedUnderTheOldEmail() {
        User user = user(EMAIL, "alice", "hash");
        when(authRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "hash")).thenReturn(true);
        when(authRepository.existsByEmail("new@example.com")).thenReturn(false);

        service.changeEmail("  New@Example.com ", "password", EMAIL);

        assertThat(user.getEmail()).isEqualTo("new@example.com");
        verify(authRepository).saveAndFlush(user);
        // Tokens are stored under the OLD email as principal_name.
        verify(tokenRevoker).revokeAllFor(EMAIL);
    }

    @Test
    void changeEmail_checksThePasswordBeforeRevealingWhetherTheEmailExists() {
        User user = user(EMAIL, "alice", "hash");
        when(authRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hash")).thenReturn(false);

        assertThatThrownBy(() -> service.changeEmail("new@example.com", "wrong", EMAIL))
                .isInstanceOf(BadCredentialsException.class);

        verify(authRepository, never()).existsByEmail(anyString());
        verify(authRepository, never()).saveAndFlush(any());
        verifyNoInteractions(tokenRevoker);
    }

    @Test
    void changeEmail_isANoOp_whenTheEmailIsUnchanged() {
        User user = user(EMAIL, "alice", "hash");
        when(authRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "hash")).thenReturn(true);

        service.changeEmail("ALICE@example.com", "password", EMAIL);

        verify(authRepository, never()).existsByEmail(anyString());
        verify(authRepository, never()).saveAndFlush(any());
        verifyNoInteractions(tokenRevoker); // the user must not be logged out for nothing
    }

    @Test
    void changeEmail_throwsDuplicate_whenEmailIsTaken() {
        User user = user(EMAIL, "alice", "hash");
        when(authRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "hash")).thenReturn(true);
        when(authRepository.existsByEmail("taken@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.changeEmail("taken@example.com", "password", EMAIL))
                .isInstanceOf(DuplicateException.class);

        assertThat(user.getEmail()).isEqualTo(EMAIL);
        verify(authRepository, never()).saveAndFlush(any());
        verifyNoInteractions(tokenRevoker);
    }

    @Test
    void changeEmail_throwsNotFound_forUnknownUser() {
        when(authRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.changeEmail("new@example.com", "password", EMAIL))
                .isInstanceOf(NotFoundException.class);
    }


    @Test
    void changeUsername_savesNormalizedUsername_withoutRevokingTokens() {
        User user = user(EMAIL, "old.name", "hash");
        when(authRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(authRepository.existsByUsername("new.name")).thenReturn(false);

        service.changeUsername("  New.Name ", EMAIL);

        assertThat(user.getUsername()).isEqualTo("new.name");
        verify(authRepository).saveAndFlush(user);
        verifyNoInteractions(tokenRevoker);
    }

    @Test
    void changeUsername_isANoOp_whenUnchanged() {
        User user = user(EMAIL, "same.name", "hash");
        when(authRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        service.changeUsername("Same.Name", EMAIL);

        verify(authRepository, never()).existsByUsername(anyString());
        verify(authRepository, never()).saveAndFlush(any());
    }

    @Test
    void changeUsername_throwsDuplicate_whenTaken() {
        User user = user(EMAIL, "old.name", "hash");
        when(authRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(authRepository.existsByUsername("taken")).thenReturn(true);

        assertThatThrownBy(() -> service.changeUsername("taken", EMAIL))
                .isInstanceOf(DuplicateException.class);

        assertThat(user.getUsername()).isEqualTo("old.name");
        verify(authRepository, never()).saveAndFlush(any());
    }

    @Test
    void changeUsername_throwsNotFound_forUnknownUser() {
        when(authRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.changeUsername("new.name", EMAIL))
                .isInstanceOf(NotFoundException.class);
    }
}
