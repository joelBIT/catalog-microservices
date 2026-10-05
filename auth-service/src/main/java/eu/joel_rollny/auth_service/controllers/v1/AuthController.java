package eu.joel_rollny.auth_service.controllers.v1;

import eu.joel_rollny.auth_service.dto.CreateUserDTO;
import jakarta.validation.Valid;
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

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public void signUp(@RequestBody @Valid CreateUserDTO user) {
        // TODO: Check if email already exists, return bad request if true
        // TODO: Check a list of emails in another source to decide if this user will have an admin role
        // TODO: Hash the password before storing it
        // TODO: Publish a USER_CREATED_EVENT so that the user service creates an empty profile and address for the user
        // TODO: Send back a JWT in a Cookie
    }
}
