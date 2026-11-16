package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.domain.Address;
import eu.joel_rollny.user_service.domain.Profile;
import eu.joel_rollny.user_service.domain.User;
import eu.joel_rollny.user_service.events.UserCreatedEvent.UserCreatedData;
import eu.joel_rollny.user_service.repositories.AddressRepository;
import eu.joel_rollny.user_service.repositories.ProfileRepository;
import eu.joel_rollny.user_service.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

/**
 * Creates a user from scratch (USER_CREATED), which involves three entities and a duplicate check.
 */
@Service
public class UserProvisioningService {
    private static final Logger logger = LoggerFactory.getLogger(UserProvisioningService.class);
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final ProfileRepository profileRepository;

    public UserProvisioningService(UserRepository userRepository, AddressRepository addressRepository, ProfileRepository profileRepository) {
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.profileRepository = profileRepository;
    }

    /** Idempotent: the same event delivered twice creates nothing the second time. */
    @Transactional
    public void createUser(UserCreatedData data) {
        if (userRepository.existsByUserId(data.userId())) {
            logger.info("User {} already exists, ignoring duplicate USER_CREATED", data.userId());
            return;
        }

        // A user always has an address and a profile, even empty ones.
        Address address = new Address();
        address.setUserId(data.userId());
        addressRepository.save(address);

        Profile profile = new Profile();
        profile.setUserId(data.userId());
        profileRepository.save(profile);

        User user = new User();
        user.setUserId(data.userId());
        user.setEmail(data.email());
        user.setUsername(data.username());
        user.setRole(data.roles().stream().sorted().collect(Collectors.joining(",")));
        user.setAddress(address);
        user.setProfile(profile);
        userRepository.save(user);

        logger.info("Provisioned user, address and profile for auth user {}", data.userId());
    }
}
