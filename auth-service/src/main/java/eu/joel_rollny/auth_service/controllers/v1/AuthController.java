package eu.joel_rollny.auth_service.controllers.v1;

import eu.joel_rollny.auth_service.dto.CredentialsDTO;
import eu.joel_rollny.auth_service.dto.UserDTO;
import eu.joel_rollny.auth_service.services.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

import static eu.joel_rollny.auth_service.utils.AuthUtils.AUTH_ENDPOINT;

/**
 * When a request is authenticated, add Set-Cookie to response so that the client will use the cookie in its subsequent
 * requests.
 */
@RestController
@Validated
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
    public UserDTO signUp(@RequestBody @Valid CredentialsDTO credentials) throws BadRequestException {
        return authService.signUp(credentials);
    }

    @PostMapping("/signin")
    public UserDTO signIn(@RequestBody @Valid CredentialsDTO credentials, HttpServletRequest request, HttpServletResponse response) throws BadRequestException {
        String email = credentials.email().trim().toLowerCase(Locale.ROOT);

        // Throws BadCredentialsException / DisabledException on failure (handled in step 4).
        Authentication authentication = authenticationManager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(email, credentials.password()));

        // Guard against session fixation: keep the session content, change its id.
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }

        SecurityContext context = securityContextHolderStrategy.createEmptyContext();
        context.setAuthentication(authentication);
        securityContextHolderStrategy.setContext(context);
        securityContextRepository.saveContext(context, request, response); // creates the session + Set-Cookie

        return authService.signIn(credentials);
    }

    @PutMapping("/password")
    public void changePassword(@RequestBody @Valid String password) {
        // TODO: Check if the request is authenticated
    }

    @PutMapping("/email")
    public void changeEmail(@RequestBody @Valid @Email String email) throws BadRequestException {
        // TODO: Check if the request is authenticated
        // TODO: Check if email already exists, return bad request if true
        // TODO: Publish a EMAIL_UPDATED_EVENT so that the user service updates the email for the user
    }

    @PutMapping("/username")
    public void changeUsername(@RequestBody @Valid @NotBlank @Size(min = 3, max = 50)
                                   @Pattern(regexp = "^[a-zA-Z0-9@._-]+$", message = "may only contain letters, digits, '@', '.', '_' and '-'")
                                   String username) throws BadRequestException {
        // TODO: Check if the request is authenticated
        // TODO: Check if username already exists, return bad request if true
        // TODO: Publish a USERNAME_UPDATED_EVENT so that the user service updates the username for the user
    }
}
