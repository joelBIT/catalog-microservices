package eu.joel_rollny.auth_service.services;

import eu.joel_rollny.auth_service.domain.User;
import eu.joel_rollny.auth_service.dto.CredentialsDTO;
import eu.joel_rollny.auth_service.dto.UserDTO;
import eu.joel_rollny.auth_service.events.OutboxWriter;
import eu.joel_rollny.auth_service.exceptions.DuplicateException;
import eu.joel_rollny.auth_service.exceptions.InvalidPasswordException;
import eu.joel_rollny.auth_service.exceptions.NotFoundException;
import eu.joel_rollny.auth_service.mappers.AuthMapper;
import eu.joel_rollny.auth_service.repositories.AuthRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTests {
    private static final long USER_ID = 42L;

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

    @InjectMocks
    private AuthServiceImpl authService;

    private User existingUser;

    @BeforeEach
    void setUp() {
        existingUser = new User();
        existingUser.setId(USER_ID);
        existingUser.setEmail("old@example.com");
        existingUser.setUsername("oldname");
        existingUser.setPasswordHash("stored-hash");
    }

    @Test
    void signUp_savesNormalizedEnabledUserWithRegularRoleAndEncodedPassword() {
        CredentialsDTO credentials = new CredentialsDTO("Anna@Example.COM", "password123");
        UserDTO expected = new UserDTO(1L, "anna@example.com", "anna@example.com", Set.of("REGULAR"));

        when(authRepository.existsByEmail("anna@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(authRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(authMapper.map(any(User.class))).thenReturn(expected);

        UserDTO result = authService.signUp(credentials);

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(authRepository).saveAndFlush(saved.capture());
        User user = saved.getValue();
        assertThat(user.getEmail()).isEqualTo("anna@example.com");
        assertThat(user.getPasswordHash()).isEqualTo("encoded-password");
        assertThat(user.getRoles()).containsExactly("REGULAR");
        assertThat(user.isEnabled()).isTrue();
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void signUp_neverStoresThePlainPassword() {
        CredentialsDTO credentials = new CredentialsDTO("anna@example.com", "password123");
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(authRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        authService.signUp(credentials);

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(authRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getPasswordHash()).isNotEqualTo("password123");
    }

    @Test
    void signUp_rejectsAnEmailThatIsAlreadyRegistered_caseInsensitively() {
        when(authRepository.existsByEmail("anna@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.signUp(new CredentialsDTO("ANNA@example.com", "password123")))
                .isInstanceOf(DuplicateException.class);

        verify(authRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder, authMapper);
    }

    @Test
    void changeEmail_updatesTheEmailAndFlushes() {
        when(authRepository.findById(USER_ID)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("current-password", "stored-hash")).thenReturn(true);
        when(authRepository.existsByEmail("new@example.com")).thenReturn(false);

        authService.changeEmail("  New@Example.com ", "current-password", USER_ID);

        assertThat(existingUser.getEmail()).isEqualTo("new@example.com");
        verify(authRepository).saveAndFlush(existingUser);
    }

    @Test
    void changeEmail_doesNotRevokeTokens_becauseTheTokenSubjectIsTheUserId() {
        when(authRepository.findById(USER_ID)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("current-password", "stored-hash")).thenReturn(true);
        when(authRepository.existsByEmail("new@example.com")).thenReturn(false);

        authService.changeEmail("new@example.com", "current-password", USER_ID);

        verifyNoInteractions(tokenRevoker);
    }

    @Test
    void changeEmail_throwsNotFoundForAnUnknownUser() {
        when(authRepository.findById(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.changeEmail("new@example.com", "current-password", USER_ID))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(passwordEncoder);
        verify(authRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    void changeEmail_checksThePasswordBeforeLookingAtOtherUsers() {
        when(authRepository.findById(USER_ID)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("wrong-password", "stored-hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.changeEmail("taken@example.com", "wrong-password", USER_ID))
                .isInstanceOf(InvalidPasswordException.class);

        // Otherwise an attacker could learn which emails exist by guessing.
        verify(authRepository, never()).existsByEmail(any(String.class));
        verify(authRepository, never()).saveAndFlush(any(User.class));
        assertThat(existingUser.getEmail()).isEqualTo("old@example.com");
    }

    @Test
    void changeEmail_doesNothingWhenTheEmailIsUnchanged_ignoringCaseAndSpaces() {
        when(authRepository.findById(USER_ID)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("current-password", "stored-hash")).thenReturn(true);

        authService.changeEmail("  OLD@example.com ", "current-password", USER_ID);

        verify(authRepository, never()).existsByEmail(any(String.class));
        verify(authRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    void changeEmail_rejectsAnEmailUsedByAnotherAccount() {
        when(authRepository.findById(USER_ID)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("current-password", "stored-hash")).thenReturn(true);
        when(authRepository.existsByEmail("taken@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.changeEmail("Taken@example.com", "current-password", USER_ID))
                .isInstanceOf(DuplicateException.class);

        verify(authRepository, never()).saveAndFlush(any(User.class));
        assertThat(existingUser.getEmail()).isEqualTo("old@example.com");
    }

    @Test
    void changePassword_storesTheEncodedNewPasswordAndRevokesAllTokensOfTheUser() {
        when(authRepository.findById(USER_ID)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("old-password", "stored-hash")).thenReturn(true);
        when(passwordEncoder.encode("new-password-1")).thenReturn("new-hash");

        authService.changePassword("old-password", "new-password-1", USER_ID);

        assertThat(existingUser.getPasswordHash()).isEqualTo("new-hash");
        verify(authRepository).save(existingUser);
        verify(tokenRevoker).revokeAllFor("42"); // tokens are stored under the user id
    }

    @Test
    void changePassword_throwsNotFoundForAnUnknownUser() {
        when(authRepository.findById(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.changePassword("old-password", "new-password-1", USER_ID))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(tokenRevoker);
        verify(authRepository, never()).save(any(User.class));
    }

    @Test
    void changePassword_rejectsAWrongCurrentPasswordWithoutChangingAnything() {
        when(authRepository.findById(USER_ID)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("wrong-password", "stored-hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.changePassword("wrong-password", "new-password-1", USER_ID))
                .isInstanceOf(InvalidPasswordException.class);

        verify(passwordEncoder, never()).encode(any(CharSequence.class));
        verify(authRepository, never()).save(any(User.class));
        verifyNoInteractions(tokenRevoker);
        assertThat(existingUser.getPasswordHash()).isEqualTo("stored-hash");
    }

    @Test
    void changeUsername_storesTheNormalizedUsernameAndFlushes() {
        when(authRepository.findById(USER_ID)).thenReturn(Optional.of(existingUser));
        when(authRepository.existsByUsername("newname")).thenReturn(false);

        authService.changeUsername("  NewName ", USER_ID);

        assertThat(existingUser.getUsername()).isEqualTo("newname");
        verify(authRepository).saveAndFlush(existingUser);
        verifyNoInteractions(tokenRevoker);
    }

    @Test
    void changeUsername_throwsNotFoundForAnUnknownUser() {
        when(authRepository.findById(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.changeUsername("newname", USER_ID))
                .isInstanceOf(NotFoundException.class);

        verify(authRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    void changeUsername_doesNothingWhenTheUsernameIsUnchanged_ignoringCaseAndSpaces() {
        when(authRepository.findById(USER_ID)).thenReturn(Optional.of(existingUser));

        authService.changeUsername("  OldName ", USER_ID);

        verify(authRepository, never()).existsByUsername(any(String.class));
        verify(authRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    void changeUsername_rejectsAUsernameUsedByAnotherAccount() {
        when(authRepository.findById(USER_ID)).thenReturn(Optional.of(existingUser));
        when(authRepository.existsByUsername("taken")).thenReturn(true);

        assertThatThrownBy(() -> authService.changeUsername("Taken", USER_ID))
                .isInstanceOf(DuplicateException.class);

        verify(authRepository, never()).saveAndFlush(any(User.class));
        assertThat(existingUser.getUsername()).isEqualTo("oldname");
    }
}
