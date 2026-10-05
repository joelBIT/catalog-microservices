package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.domain.Profile;
import eu.joel_rollny.user_service.dto.ProfileDTO;
import eu.joel_rollny.user_service.exceptions.NotFoundException;
import eu.joel_rollny.user_service.mappers.UserMapper;
import eu.joel_rollny.user_service.repositories.ProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Profiles cannot be deleted by themselves due to being tied to a user. A user always has an address and a profile,
 * even if they are empty. A user must be deleted in order to have the address and profile deleted in a cascade.
 */
@Service
public class ProfileServiceImpl implements ProfileService {

    private final ProfileRepository profileRepository;
    private final UserMapper userMapper;
    private static final Logger logger = LoggerFactory.getLogger(ProfileServiceImpl.class);

    public ProfileServiceImpl(ProfileRepository profileRepository, UserMapper userMapper) {
        this.profileRepository = profileRepository;
        this.userMapper = userMapper;
    }

    @Override
    public ProfileDTO getProfileById(long profileId) {
        logger.info("Fetching profile with id: {}", profileId);

        ProfileDTO profileDTO = profileRepository.findById(profileId)
                .map(userMapper::map)
                .orElseThrow(() -> {
                    logger.error("Profile with id: {} not found", profileId);
                    return new NotFoundException("No profile found for profile id " + profileId);
                });

        logger.info("Successfully fetched profile with id: {}", profileId);
        return profileDTO;
    }

    @Override
    public ProfileDTO updateProfile(ProfileDTO profile) {
        logger.info("Updating profile with id: {}", profile.id());

        if (!profileRepository.existsById(profile.id())) {
            logger.warn("Profile with id {} not found when trying to update profile", profile.id());
            throw new NotFoundException("Profile with id " + profile.id() + " not found");
        }
        Profile updatedProfile = profileRepository.save(userMapper.map(profile));

        logger.info("Updated profile with id: {}", profile.id());
        return userMapper.map(updatedProfile);
    }
}
