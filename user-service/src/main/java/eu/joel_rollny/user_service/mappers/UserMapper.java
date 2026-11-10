package eu.joel_rollny.user_service.mappers;

import eu.joel_rollny.user_service.domain.Address;
import eu.joel_rollny.user_service.domain.Profile;
import eu.joel_rollny.user_service.domain.User;
import eu.joel_rollny.user_service.dto.AddressDTO;
import eu.joel_rollny.user_service.dto.ProfileDTO;
import eu.joel_rollny.user_service.dto.UserDTO;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserDTO map(User user) {
        return new UserDTO(
                user.getId(),
                user.getUserId(),
                user.getEmail(),
                user.getUsername(),
                user.getRole(),
                this.map(user.getAddress()),
                this.map(user.getProfile())
        );
    }

    public AddressDTO map(Address address) {
        return new AddressDTO(
                address.getId(),
                address.getUserId(),
                address.getStreet(),
                address.getZipCode(),
                address.getCity(),
                address.getCountry()
        );
    }

    public ProfileDTO map(Profile profile) {
        return new ProfileDTO(
                profile.getId(),
                profile.getUserId(),
                profile.getFirstName(),
                profile.getLastName(),
                profile.getImageUri(),
                profile.getPhone(),
                profile.getBio(),
                profile.getBirthDate()
        );
    }
}
