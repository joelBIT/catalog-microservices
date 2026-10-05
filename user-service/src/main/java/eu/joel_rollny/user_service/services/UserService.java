package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.dto.AddressDTO;
import eu.joel_rollny.user_service.dto.ProfileDTO;
import eu.joel_rollny.user_service.dto.UserDTO;
import eu.joel_rollny.user_service.dto.UserListDTO;

public interface UserService {
    UserDTO getUserById(long id);
    UserListDTO getUsers(int pageNumber, int pageSize);
    AddressDTO getAddressByUserId(long userId);
    ProfileDTO getProfileByUserId(long userId);
}
