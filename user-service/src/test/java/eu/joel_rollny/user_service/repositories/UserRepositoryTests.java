package eu.joel_rollny.user_service.repositories;

import eu.joel_rollny.user_service.domain.Address;
import eu.joel_rollny.user_service.domain.Profile;
import eu.joel_rollny.user_service.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTests {

    @Autowired
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    public void createUser() {
        this.user = new User();
        Profile profile = new Profile();
        Address address = new Address();
        user.setUserId(55L);
        profile.setUserId(user.getUserId());
        address.setUserId(user.getUserId());
        user.setAddress(address);
        user.setProfile(profile);
        user.setEmail("test@gmail.com");
        user.setUsername("tester");

        userRepository.save(user);
    }

    @Test
    public void shouldReturnUserById() {
        User user = userRepository.findById(this.user.getId()).orElse(null);

        assertNotNull(user);
        assertEquals(this.user.getUserId(), user.getUserId());
        assertEquals(this.user.getAddress().getUserId(), user.getAddress().getUserId());
        assertEquals(this.user.getProfile().getUserId(), user.getProfile().getUserId());
    }
}
