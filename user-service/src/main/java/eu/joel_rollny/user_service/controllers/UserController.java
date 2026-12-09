package eu.joel_rollny.user_service.controllers;

import eu.joel_rollny.user_service.dto.AddressDTO;
import eu.joel_rollny.user_service.dto.ProfileDTO;
import eu.joel_rollny.user_service.dto.UserDTO;
import eu.joel_rollny.user_service.dto.UserListDTO;
import eu.joel_rollny.user_service.services.UserService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static eu.joel_rollny.user_service.utils.ServiceUtils.USERS_ENDPOINT;
import static eu.joel_rollny.user_service.utils.ServiceUtils.userId;

/**
 * There is no POST mapping for creating a user since a user is created automatically by listening
 * for a USER_CREATED_EVENT. A USER_CREATED_EVENT is published by the Auth Service when a new user register.
 * There is no PUT endpoint for users since email and password (and role) are updated in the Auth Service.
 */
@RestController
@Validated
@RequestMapping(USERS_ENDPOINT)
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Used when a user wants to retrieve information about themselves.
     */
    @GetMapping("/me")
    public UserDTO getMe(@AuthenticationPrincipal Jwt jwt) {
        return userService.getUserById(userId(jwt));
    }

    @GetMapping("/{user_id}")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('SCOPE_api.read')")
    public UserDTO getUser(@PathVariable("user_id") Long userId) {
        return userService.getUserById(userId);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('SCOPE_api.read')")
    public UserListDTO getUsers(
            @RequestParam(value = "pageNumber", defaultValue = "0") @Min(0) int pageNumber,
            @RequestParam(value = "pageSize", defaultValue = "15") @Min(1) @Max(100) int pageSize) {
        return userService.getUsers(pageNumber, pageSize);
    }

    @GetMapping("/{user_id}/address")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('SCOPE_api.read')")
    public AddressDTO getAddress(@PathVariable("user_id") Long userId) {
        return userService.getAddressByUserId(userId);
    }

    @GetMapping("/{user_id}/profile")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('SCOPE_api.read')")
    public ProfileDTO getProfile(@PathVariable("user_id") Long userId) {
        return userService.getProfileByUserId(userId);
    }
}
