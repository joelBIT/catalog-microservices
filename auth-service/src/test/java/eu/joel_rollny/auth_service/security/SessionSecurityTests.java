package eu.joel_rollny.auth_service.security;

import eu.joel_rollny.auth_service.repositories.AuthRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionSecurityTests {

    @Mock
    private AuthRepository authRepository;

    private SessionSecurity sessionSecurity;
    private final Authentication authentication = UsernamePasswordAuthenticationToken.authenticated("5", null, List.of());

    @BeforeEach
    void setUp() {
        sessionSecurity = new SessionSecurity(authRepository);
    }

    /** Stamps a fresh session the same way the login code does, and returns it. */
    private MockHttpSession stampedSession(long version) {
        when(authRepository.findSecurityVersion(5L)).thenReturn(Optional.of(version));
        MockHttpServletRequest request = new MockHttpServletRequest();
        sessionSecurity.stamp(request, authentication);
        return (MockHttpSession) request.getSession(false);
    }

    @Test
    void stampCreatesASessionAndItIsCurrentWhileTheVersionMatches() {
        MockHttpSession session = stampedSession(3L);
        when(authRepository.findActiveSecurityVersion(5L)).thenReturn(Optional.of(3L));

        assertNotNull(session);
        assertTrue(sessionSecurity.isCurrent(session, authentication));
    }

    @Test
    void sessionIsNotCurrentAfterTheVersionMovedOn() {
        MockHttpSession session = stampedSession(3L);
        when(authRepository.findActiveSecurityVersion(5L)).thenReturn(Optional.of(4L));

        assertFalse(sessionSecurity.isCurrent(session, authentication));
    }

    @Test
    void sessionIsNotCurrentWhenTheUserIsDisabledOrGone() {
        MockHttpSession session = stampedSession(3L);
        when(authRepository.findActiveSecurityVersion(5L)).thenReturn(Optional.empty());

        assertFalse(sessionSecurity.isCurrent(session, authentication));
    }

    @Test
    void unstampedSessionFailsClosedWithoutTouchingTheDatabase() {
        assertFalse(sessionSecurity.isCurrent(new MockHttpSession(), authentication));

        verifyNoInteractions(authRepository);
    }

    @Test
    void nonNumericPrincipalNameIsNotCurrent() {
        MockHttpSession session = stampedSession(3L);
        Authentication clientAuthentication = UsernamePasswordAuthenticationToken.authenticated("web-app", null, List.of());

        assertFalse(sessionSecurity.isCurrent(session, clientAuthentication));
        verify(authRepository, never()).findActiveSecurityVersion(anyLong());
    }

    @Test
    void stampFailsWhenTheUserDoesNotExist() {
        when(authRepository.findSecurityVersion(5L)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> sessionSecurity.stamp(new MockHttpServletRequest(), authentication));
    }

    @Test
    void stampingAgainReplacesTheOldVersion() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        when(authRepository.findSecurityVersion(5L)).thenReturn(Optional.of(1L), Optional.of(2L));
        when(authRepository.findActiveSecurityVersion(5L)).thenReturn(Optional.of(2L));

        sessionSecurity.stamp(request, authentication);
        sessionSecurity.stamp(request, authentication);

        assertTrue(sessionSecurity.isCurrent(request.getSession(false), authentication));
    }
}
