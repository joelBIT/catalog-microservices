package eu.joel_rollny.user_service.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * There is no POST mapping for creating a user since a user is created automatically by listening
 * for a USER_CREATED_EVENT. A USER_CREATED_EVENT is published by the AuthService when a new user register.
 */
@RestController
@RequestMapping("/api/v1/users")
public class UserController {
}
