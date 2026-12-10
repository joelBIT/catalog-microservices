package eu.joel_rollny.auth_service.security;

import eu.joel_rollny.auth_service.repositories.AuthRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class SessionSecurity {
    private static final String VERSION_ATTRIBUTE = SessionSecurity.class.getName() + ".SECURITY_VERSION";
    private final AuthRepository authRepository;

    public SessionSecurity(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    /** Call right after a successful login, once the session holds the SecurityContext. */
    public void stamp(HttpServletRequest request, Authentication authentication) {
        long userId = Long.parseLong(authentication.getName());
        long version = authRepository.findSecurityVersion(userId)
                .orElseThrow(() -> new IllegalStateException("Authenticated user vanished"));
        request.getSession(true).setAttribute(VERSION_ATTRIBUTE, version);
    }

    /** False when the session was never stamped, the user is gone or disabled, or the version moved on. */
    public boolean isCurrent(HttpSession session, Authentication authentication) {
        if (!(session.getAttribute(VERSION_ATTRIBUTE) instanceof Long stamped)) {
            return false; // fail closed: an unstamped session is re-authenticated
        }
        try {
            return authRepository.findActiveSecurityVersion(Long.parseLong(authentication.getName()))
                    .filter(stamped::equals)
                    .isPresent();
        } catch (NumberFormatException e) {
            return false;
        }
    }
}