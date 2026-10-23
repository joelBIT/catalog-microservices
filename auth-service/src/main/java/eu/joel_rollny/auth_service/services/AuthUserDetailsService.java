package eu.joel_rollny.auth_service.services;

import eu.joel_rollny.auth_service.domain.User;
import eu.joel_rollny.auth_service.repositories.AuthRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Lets people log in with their email address. The gateway sets sub to the principal name, which is the username
 * in AuthUserDetailsService. The controller then calls findByEmail(jwt.getSubject())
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
        User user = authRepository.findByEmail(key).orElseThrow(() -> new UsernameNotFoundException("Unknown user"));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities(user.getRoles().stream()
                        .map(r -> "ROLE_" + r.toUpperCase(Locale.ROOT))
                        .toArray(String[]::new))
                .disabled(!user.isEnabled())
                .build();
    }
}
