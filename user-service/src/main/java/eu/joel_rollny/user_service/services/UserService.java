package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.dto.AddressDTO;
import eu.joel_rollny.user_service.dto.ProfileDTO;
import eu.joel_rollny.user_service.dto.UserDTO;

public interface UserService {
    UserDTO getUserById(long userId);
    AddressDTO getAddressByUserId(long userId);
    ProfileDTO getProfileByUserId(long userId);
}
