package eu.joel_rollny.auth_service.security;

import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Locale;
import java.util.Set;

public class AuthUserPrincipal implements UserDetails, CredentialsContainer {
    private final Long id;
    private final String email;
    private final String handle;   // the user's username (not the login name)
    private final Set<String> roles;
    private final boolean enabled;
    private String passwordHash;

    public AuthUserPrincipal(Long id, String email, String handle, String passwordHash, Set<String> roles, boolean enabled) {
        this.id = id;
        this.email = email;
        this.handle = handle;
        this.passwordHash = passwordHash;
        this.roles = Set.copyOf(roles);
        this.enabled = enabled;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getHandle() { return handle; }
    public Set<String> getRoles() { return roles; }

    /**
     * Returns the user id, not the email.
     *
     * Spring uses this value as the authentication name, and Spring Authorization Server stores it as
     * principal_name and uses it as the "sub" of every token, introspection response and /userinfo response.
     * The id never changes, so "sub" is stable (OIDC requires that) and changing the email or username
     * no longer changes who the user is. People still LOG IN with their email: AuthUserDetailsService
     * looks the user up by email and returns this principal.
     */
    @Override
    public String getUsername() {
        return String.valueOf(id);
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r.toUpperCase(Locale.ROOT))).toList();
    }

    @Override
    public void eraseCredentials() {
        this.passwordHash = null;
    }
}