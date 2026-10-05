package eu.joel_rollny.user_service.mappers;

import eu.joel_rollny.user_service.domain.Address;
import eu.joel_rollny.user_service.domain.Profile;
import eu.joel_rollny.user_service.domain.User;
import eu.joel_rollny.user_service.dto.AddressDTO;
import eu.joel_rollny.user_service.dto.ProfileDTO;
import eu.joel_rollny.user_service.dto.UserDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class UserMapperTests {

    private UserMapper userMapper;
    private final User user = new User();
    private final Profile profile = new Profile();
    private final Address address = new Address();

    @BeforeEach
    public void createUser() {
        userMapper = new UserMapper();
        user.setId(109L);
        user.setUserId(567L);
        user.setEmail("test@gmail.com");
        user.setUsername("Tester");
        user.setRole("Admin");

        profile.setBio("Long long bio");
        profile.setBirthDate(LocalDate.now());
        profile.setId(3L);
        profile.setUserId(user.getUserId());
        profile.setFirstName("Karl");
        profile.setLastName("Kurtz");
        profile.setPhone("+08429384");
        profile.setImageUri("http://nodomain/Profileimage.jpg");
        user.setProfile(profile);

        address.setUserId(user.getUserId());
        address.setId(4L);
        address.setCity("Oslo");
        address.setCountry("Norway");
        address.setStreet("Karlruhe street 4");
        address.setZipCode("38427");
        user.setAddress(address);
    }

    @Test
    public void shouldConvertUserToUserDto() {
        UserDTO result = userMapper.map(user);

        assertEquals(user.getId(), result.id());
        assertEquals(user.getUserId(), result.userId());
        assertEquals(user.getUsername(), result.username());
        assertEquals(user.getRole(), result.role());
        assertEquals(user.getEmail(), result.email());
        assertEquals(user.getAddress().getUserId(), result.address().userId());
        assertEquals(user.getAddress().getId(), result.address().id());
        assertEquals(user.getAddress().getCity(), result.address().city());
        assertEquals(user.getAddress().getCountry(), result.address().country());
        assertEquals(user.getAddress().getZipCode(), result.address().zipCode());
        assertEquals(user.getAddress().getStreet(), result.address().street());
        assertEquals(user.getProfile().getUserId(), result.profile().userId());
        assertEquals(user.getProfile().getId(), result.profile().id());
        assertEquals(user.getProfile().getBio(), result.profile().bio());
        assertEquals(user.getProfile().getBirthDate(), result.profile().birthDate());
        assertEquals(user.getProfile().getFirstName(), result.profile().firstName());
        assertEquals(user.getProfile().getLastName(), result.profile().lastName());
        assertEquals(user.getProfile().getPhone(), result.profile().phone());
        assertEquals(user.getProfile().getImageUri(), result.profile().imageUri());
    }

    @Test
    public void shouldConvertProfileToProfileDto() {
        ProfileDTO result = userMapper.map(profile);

        assertEquals(profile.getId(), result.id());
        assertEquals(profile.getUserId(), result.userId());
        assertEquals(profile.getBio(), result.bio());
        assertEquals(profile.getBirthDate(), result.birthDate());
        assertEquals(profile.getFirstName(), result.firstName());
        assertEquals(profile.getLastName(), result.lastName());
        assertEquals(profile.getPhone(), result.phone());
        assertEquals(profile.getImageUri(), result.imageUri());
    }

    @Test
    public void shouldConvertAddressToAddressDto() {
        AddressDTO result = userMapper.map(address);

        assertEquals(address.getId(), result.id());
        assertEquals(address.getUserId(), result.userId());
        assertEquals(address.getCity(), result.city());
        assertEquals(address.getCountry(), result.country());
        assertEquals(address.getZipCode(), result.zipCode());
        assertEquals(address.getStreet(), result.street());
    }
}
