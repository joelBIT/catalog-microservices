package eu.joel_rollny.user_service.controllers;

import eu.joel_rollny.user_service.dto.AddressDTO;
import eu.joel_rollny.user_service.dto.ProfileDTO;
import eu.joel_rollny.user_service.dto.UserDTO;
import eu.joel_rollny.user_service.dto.UserListDTO;
import eu.joel_rollny.user_service.services.UserService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * There is no POST mapping for creating a user since a user is created automatically by listening
 * for a USER_CREATED_EVENT. A USER_CREATED_EVENT is published by the AuthService when a new user register.
 */
@RestController
@Validated
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{user_id}")
    public UserDTO getUser(@PathVariable("user_id") Long id) {
        // TODO: Make a check if the user who performs the request has the userId of this user (or has admin role)
        return userService.getUserById(id);
    }

    @GetMapping
    public UserListDTO getUsers(
            @RequestParam(value = "pageNumber", defaultValue = "0", required = false) int pageNumber,
            @RequestParam(value = "pageSize", defaultValue = "15", required = false) int pageSize) {
        return userService.getUsers(pageNumber, pageSize);
    }

    @GetMapping("/{user_id}/address")
    public AddressDTO getAddress(@PathVariable("user_id") Long id) {
        // TODO: Make a check if the user who performs the request has the userId of this user (or has admin role)
        return userService.getAddressByUserId(id);
    }

    @GetMapping("/{user_id}/profile")
    public ProfileDTO getProfile(@PathVariable("user_id") Long id) {
        // TODO: Make sure the request is authenticated
        return userService.getProfileByUserId(id);      // A profile can be viewed by any authenticated user
    }
}
