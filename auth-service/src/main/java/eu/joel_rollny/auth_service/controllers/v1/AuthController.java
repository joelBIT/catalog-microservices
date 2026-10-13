package eu.joel_rollny.auth_service.controllers.v1;

import eu.joel_rollny.auth_service.dto.CredentialsDTO;
import eu.joel_rollny.auth_service.dto.UserDTO;
import eu.joel_rollny.auth_service.services.AuthService;
import jakarta.validation.Valid;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * When a request is authenticated, add Set-Cookie to response so that the client will use the cookie in its subsequent
 * requests.
 */
@RestController
@Validated
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public void signUp(@RequestBody @Valid CredentialsDTO credentials) throws BadRequestException {
        UserDTO user = authService.signUp(credentials);
        // TODO: Send back a JWT in a Cookie
    }

    @PostMapping("/signin")
    public void signIn(@RequestBody @Valid CredentialsDTO credentials) throws BadRequestException {
        UserDTO user = authService.signIn(credentials);
        // TODO: Send back a JWT in a Cookie
    }

    @PutMapping("/password")
    public void changePassword(@RequestBody @Valid String password) {
        // TODO: Check if the request is authenticated
    }

    @PutMapping("/email")
    public void changeEmail(@RequestBody @Valid String email) throws BadRequestException {
        // TODO: Check if the request is authenticated
        // TODO: Check if email already exists, return bad request if true
        // TODO: Publish an EMAIL_UPDATED_EVENT so that the user service updates the email for the user
    }
}
