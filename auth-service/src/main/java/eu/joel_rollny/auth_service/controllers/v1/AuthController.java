package eu.joel_rollny.auth_service.controllers.v1;

import eu.joel_rollny.auth_service.dto.CredentialsDTO;
import eu.joel_rollny.auth_service.dto.UserDTO;
import eu.joel_rollny.auth_service.services.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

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

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public void signUp(@RequestBody @Valid CredentialsDTO credentials) throws BadRequestException {
        UserDTO user = authService.signUp(credentials);
        // TODO: Send back a JWT in a Cookie
        // TODO: Set default username to be equal to the email address since it is unique and can be changed later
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
