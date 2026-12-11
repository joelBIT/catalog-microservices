package eu.joel_rollny.auth_service.security;

import eu.joel_rollny.auth_service.configs.SessionStampingSuccessHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SessionStampingSuccessHandlerTests {

    @Mock
    private SessionSecurity sessionSecurity;

    private final Authentication authentication = UsernamePasswordAuthenticationToken.authenticated("5", null, List.of());

    @Test
    void stampsTheSessionAfterALoginFormSuccess() throws Exception {
        SessionStampingSuccessHandler handler = new SessionStampingSuccessHandler(sessionSecurity);
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/login");
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationSuccess(request, response, authentication);

        verify(sessionSecurity).stamp(request, authentication);
        assertEquals("/", response.getRedirectedUrl(), "without a saved request the default target is used");
    }

    @Test
    void stillResumesTheSavedAuthorizeRequest() throws Exception {
        SessionStampingSuccessHandler handler = new SessionStampingSuccessHandler(sessionSecurity);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/oauth2/authorize");
        request.setQueryString("client_id=web-app");
        request.addParameter("client_id", "web-app");
        MockHttpServletResponse response = new MockHttpServletResponse();
        new HttpSessionRequestCache().saveRequest(request, response);

        handler.onAuthenticationSuccess(request, response, authentication);

        verify(sessionSecurity).stamp(request, authentication);
        assertNotNull(response.getRedirectedUrl());
        assertTrue(response.getRedirectedUrl().contains("/oauth2/authorize"),
                "redirected to " + response.getRedirectedUrl());
    }
}
