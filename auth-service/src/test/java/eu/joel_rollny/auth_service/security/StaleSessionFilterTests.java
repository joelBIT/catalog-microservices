package eu.joel_rollny.auth_service.security;

import eu.joel_rollny.auth_service.configs.StaleSessionFilter;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StaleSessionFilterTests {

    @Mock
    private SessionSecurity sessionSecurity;

    private StaleSessionFilter filter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private MockHttpSession session;
    private final Authentication user = UsernamePasswordAuthenticationToken.authenticated("5", null, List.of());

    private final AtomicBoolean chainCalled = new AtomicBoolean();
    private final AtomicReference<Authentication> authenticationSeenByChain = new AtomicReference<>();
    private final FilterChain chain = (req, res) -> {
        chainCalled.set(true);
        authenticationSeenByChain.set(SecurityContextHolder.getContext().getAuthentication());
    };

    @BeforeEach
    void setUp() {
        filter = new StaleSessionFilter(sessionSecurity);
        request = new MockHttpServletRequest("GET", "/oauth2/authorize");
        response = new MockHttpServletResponse();
        session = new MockHttpSession();
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void currentSessionIsLeftAlone() throws Exception {
        request.setSession(session);
        SecurityContextHolder.getContext().setAuthentication(user);
        when(sessionSecurity.isCurrent(session, user)).thenReturn(true);

        filter.doFilter(request, response, chain);

        assertTrue(chainCalled.get());
        assertFalse(session.isInvalid());
        assertSame(user, authenticationSeenByChain.get());
    }

    @Test
    void staleSessionIsInvalidatedAndTheRequestContinuesAsAnonymous() throws Exception {
        request.setSession(session);
        SecurityContextHolder.getContext().setAuthentication(user);
        when(sessionSecurity.isCurrent(session, user)).thenReturn(false);

        filter.doFilter(request, response, chain);

        assertTrue(session.isInvalid());
        assertTrue(chainCalled.get(), "the chain still runs, so the normal login redirect can happen");
        assertNull(authenticationSeenByChain.get());
    }

    @Test
    void requestWithoutASessionIsNotChecked() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(user);

        filter.doFilter(request, response, chain);

        assertTrue(chainCalled.get());
        assertSame(user, authenticationSeenByChain.get());
        verifyNoInteractions(sessionSecurity);
    }

    @Test
    void requestWithoutAuthenticationIsNotChecked() throws Exception {
        request.setSession(session);

        filter.doFilter(request, response, chain);

        assertTrue(chainCalled.get());
        assertFalse(session.isInvalid());
        verifyNoInteractions(sessionSecurity);
    }

    @Test
    void anonymousAuthenticationIsNotChecked() throws Exception {
        request.setSession(session);
        Authentication anonymous = new AnonymousAuthenticationToken(
                "key", "anonymousUser", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS")));
        SecurityContextHolder.getContext().setAuthentication(anonymous);

        filter.doFilter(request, response, chain);

        assertTrue(chainCalled.get());
        assertFalse(session.isInvalid());
        verifyNoInteractions(sessionSecurity);
    }
}
