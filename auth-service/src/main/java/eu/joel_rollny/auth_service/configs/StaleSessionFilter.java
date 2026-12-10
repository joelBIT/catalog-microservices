package eu.joel_rollny.auth_service.configs;

import eu.joel_rollny.auth_service.security.SessionSecurity;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class StaleSessionFilter extends OncePerRequestFilter {
    private final SessionSecurity sessionSecurity;

    public StaleSessionFilter(SessionSecurity sessionSecurity) {
        this.sessionSecurity = sessionSecurity;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (session != null && authentication != null && !(authentication instanceof AnonymousAuthenticationToken)
                && !sessionSecurity.isCurrent(session, authentication)) {
            session.invalidate();
            SecurityContextHolder.clearContext(); // continue as anonymous, so the normal login redirect happens
        }
        chain.doFilter(request, response);
    }
}