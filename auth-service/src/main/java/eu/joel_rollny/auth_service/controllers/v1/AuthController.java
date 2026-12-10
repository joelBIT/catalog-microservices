package eu.joel_rollny.auth_service.controllers.v1;

import eu.joel_rollny.auth_service.dto.*;
import eu.joel_rollny.auth_service.security.SessionSecurity;
import eu.joel_rollny.auth_service.services.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

import static eu.joel_rollny.auth_service.utils.AuthUtils.AUTH_ENDPOINT;
import static eu.joel_rollny.auth_service.utils.AuthUtils.userId;

@RestController
@RequestMapping(AUTH_ENDPOINT)
public class AuthController {
    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final SessionSecurity sessionSecurity;
    private final SecurityContextHolderStrategy securityContextHolderStrategy = SecurityContextHolder.getContextHolderStrategy();

    public AuthController(AuthService authService, AuthenticationManager authenticationManager, SecurityContextRepository securityContextRepository, SessionSecurity sessionSecurity) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.sessionSecurity = sessionSecurity;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDTO signUp(@RequestBody @Valid CredentialsDTO credentials) {
        return authService.signUp(credentials);
    }

    @PostMapping("/signin")
    public UserDTO signIn(@RequestBody @Valid CredentialsDTO credentials, HttpServletRequest request, HttpServletResponse response) {
        String email = credentials.email().trim().toLowerCase(Locale.ROOT);

        Authentication authentication = authenticationManager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(email, credentials.password()));

        if (request.getSession(false) != null) {
            request.changeSessionId();
        }

        SecurityContext context = securityContextHolderStrategy.createEmptyContext();
        context.setAuthentication(authentication);
        securityContextHolderStrategy.setContext(context);
        securityContextRepository.saveContext(context, request, response);
        sessionSecurity.stamp(request, authentication);

        return authService.getUser(Long.parseLong(authentication.getName()));
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('SCOPE_api.write')")
    public void changePassword(@RequestBody @Valid ChangePasswordDTO dto, @AuthenticationPrincipal Jwt jwt) {
        authService.changePassword(dto.currentPassword(), dto.newPassword(), userId(jwt));
    }

    @PutMapping("/email")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('SCOPE_api.write')")
    public void changeEmail(@RequestBody @Valid ChangeEmailDTO dto, @AuthenticationPrincipal Jwt jwt) {
        authService.changeEmail(dto.email(), dto.currentPassword(), userId(jwt));
    }

    @PutMapping("/username")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('SCOPE_api.write')")
    public void changeUsername(@RequestBody @Valid ChangeUsernameDTO dto, @AuthenticationPrincipal Jwt jwt) {
        authService.changeUsername(dto.username(), userId(jwt));
    }

    /**
     * An admin can enable/disable any user account.
     */
    @PutMapping("/enabled")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('SCOPE_api.write')")
    public void setEnabled(@RequestBody @Valid ChangeStatusDTO dto) {
        authService.setEnabled(dto.userId(), dto.isEnabled());
    }

    /**
     * An admin can change roles for any user.
     */
    @PutMapping("/users/{user_id}/roles")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('SCOPE_api.write')")
    public void changeRoles(@PathVariable("user_id") long userId, @RequestBody @Valid ChangeRolesDTO dto) {
        authService.changeRoles(userId, dto.roles());
    }
}
