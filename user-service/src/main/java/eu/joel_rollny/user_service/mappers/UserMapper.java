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

    public Address map(AddressDTO addressDTO) {
        Address address = new Address();
        address.setCity(addressDTO.city());
        address.setCountry(addressDTO.country());
        address.setId(addressDTO.id());
        address.setStreet(addressDTO.street());
        address.setZipCode(addressDTO.zipCode());
        address.setUserId(addressDTO.userId());

        return address;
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

    public Profile map(ProfileDTO profileDTO) {
        Profile profile = new Profile();
        profile.setId(profileDTO.id());
        profile.setBio(profileDTO.bio());
        profile.setBirthDate(profileDTO.birthDate());
        profile.setFirstName(profileDTO.firstName());
        profile.setLastName(profileDTO.lastName());
        profile.setImageUri(profileDTO.imageUri());
        profile.setPhone(profileDTO.phone());
        profile.setUserId(profileDTO.userId());

        return profile;
    }
}
