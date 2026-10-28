package eu.joel_rollny.auth_service.services;

import eu.joel_rollny.auth_service.repositories.AuthRepository;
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
        eu.joel_rollny.auth_service.domain.User user = authRepository.findByEmail(key).orElseThrow(() -> new UsernameNotFoundException("Unknown user"));

        // A plain Spring User, so Spring Authorization Server can store and reload it as JSON.
        // The name is the user id, which becomes "sub" in tokens.
        return org.springframework.security.core.userdetails.User
                .withUsername(String.valueOf(user.getId()))
                .password(user.getPasswordHash())
                .authorities(user.getRoles().stream()
                        .map(role -> "ROLE_" + role.toUpperCase(Locale.ROOT))
                        .toArray(String[]::new))
                .disabled(!user.isEnabled())
                .build();
    }
}