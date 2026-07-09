package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.dto.AddressDTO;
import eu.joel_rollny.user_service.dto.ProfileDTO;
import eu.joel_rollny.user_service.dto.UserDTO;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Override
    public UserDTO getUserById(long userId) {
        return null;
    }

    @Override
    public AddressDTO getAccountByUserId(long userId) {
        return null;
    }

    @Override
    public ProfileDTO getProfileByUserId(long userId) {
        return null;
    }
}
