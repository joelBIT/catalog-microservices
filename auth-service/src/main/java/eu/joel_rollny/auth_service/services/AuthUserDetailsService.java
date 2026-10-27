package eu.joel_rollny.auth_service.services;

import eu.joel_rollny.auth_service.domain.User;
import eu.joel_rollny.auth_service.repositories.AuthRepository;
import eu.joel_rollny.auth_service.security.AuthUserPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Lets people log in with their email address. The "login" parameter is what the user typed (the email).
 * The returned principal's name is the user ID (see AuthUserPrincipal.getUsername()), and that ID becomes
 * the token subject, so controllers and services look users up by ID, not by email.
 */
@Service
public class AuthUserDetailsService implements UserDetailsService {
    private final AuthRepository authRepository;

    public AuthUserDetailsService(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        String key = login.trim().toLowerCase(Locale.ROOT);
        User user = authRepository.findByEmail(key)
                .orElseThrow(() -> new UsernameNotFoundException("Unknown user"));

        return new AuthUserPrincipal(
                user.getId(), user.getEmail(), user.getUsername(),
                user.getPasswordHash(), user.getRoles(), user.isEnabled());
    }
}
