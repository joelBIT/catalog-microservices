package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.dto.AddressDTO;
import eu.joel_rollny.user_service.dto.ProfileDTO;
import eu.joel_rollny.user_service.dto.UserDTO;
import eu.joel_rollny.user_service.dto.UserListDTO;

public interface UserService {
    /** @param userId the auth-service user id (User.userId), the "sub" claim of the token */
    UserDTO getUserById(long userId);

    UserListDTO getUsers(int pageNumber, int pageSize);

    /** @param userId the auth-service user id (User.userId) */
    AddressDTO getAddressByUserId(long userId);

    /** @param userId the auth-service user id (User.userId) */
    ProfileDTO getProfileByUserId(long userId);
}
