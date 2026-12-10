package eu.joel_rollny.auth_service.configs;

import eu.joel_rollny.auth_service.security.SessionSecurity;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class SessionStampingSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {
    private final SessionSecurity sessionSecurity;

    public SessionStampingSuccessHandler(SessionSecurity sessionSecurity) {
        this.sessionSecurity = sessionSecurity;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        sessionSecurity.stamp(request, authentication);
        super.onAuthenticationSuccess(request, response, authentication); // still resumes the saved /oauth2/authorize request
    }
}