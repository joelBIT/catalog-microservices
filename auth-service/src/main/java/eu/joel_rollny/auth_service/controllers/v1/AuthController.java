package eu.joel_rollny.auth_service.controllers.v1;

import eu.joel_rollny.auth_service.dto.*;
import eu.joel_rollny.auth_service.security.AuthUserPrincipal;
import eu.joel_rollny.auth_service.services.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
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

@RestController
@RequestMapping(AUTH_ENDPOINT)
public class AuthController {
    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final SecurityContextHolderStrategy securityContextHolderStrategy = SecurityContextHolder.getContextHolderStrategy();

    public AuthController(AuthService authService, AuthenticationManager authenticationManager, SecurityContextRepository securityContextRepository) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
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

        AuthUserPrincipal principal = (AuthUserPrincipal) authentication.getPrincipal();
        return new UserDTO(principal.getId(), principal.getEmail(), principal.getHandle(), principal.getRoles());
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('SCOPE_api.write')")
    public void changePassword(@RequestBody @Valid ChangePasswordDTO dto, @AuthenticationPrincipal Jwt jwt) {
        authService.changePassword(dto.currentPassword(), dto.newPassword(), userId(jwt));
    }

    /**
     * Change the email address of the currently authenticated user.
     * This will also revoke all existing tokens for the user, so they will need to log in again with the new email.
     * If switch the subject to the user id, an email change no longer invalidates anything,
     * and the revoke can be skipped entirely.
     */
    @PutMapping("/email")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('SCOPE_api.write')")
    public void changeEmail(@RequestBody @Valid ChangeEmailDTO dto, @AuthenticationPrincipal Jwt jwt) {
        authService.changeEmail(dto.email(), dto.currentPassword(), userId(jwt));

        // TODO: Publish a EMAIL_UPDATED_EVENT so that the user service updates the email for the user
    }

    @PutMapping("/username")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('SCOPE_api.write')")
    public void changeUsername(@RequestBody @Valid ChangeUsernameDTO dto, @AuthenticationPrincipal Jwt jwt) {
        authService.changeUsername(dto.username(), userId(jwt));
        // TODO: Publish a USERNAME_UPDATED_EVENT so that the user service updates the username for the user
    }

    /**
     * The "sub" claim of the internal JWT is the user ID. A token without a numeric subject (for example a
     * client-credentials token, whose subject is a client id) does not belong to a user and is refused.
     */
    private static long userId(Jwt jwt) {
        try {
            return Long.parseLong(jwt.getSubject());
        } catch (NumberFormatException e) {
            throw new AccessDeniedException("Token does not belong to a user");
        }
    }
}
