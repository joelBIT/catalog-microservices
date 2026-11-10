package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.domain.Profile;
import eu.joel_rollny.user_service.dto.ProfileDTO;
import eu.joel_rollny.user_service.dto.ProfileListDTO;
import eu.joel_rollny.user_service.exceptions.NotFoundException;
import eu.joel_rollny.user_service.mappers.UserMapper;
import eu.joel_rollny.user_service.repositories.ProfileRepository;
import org.apache.coyote.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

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
    public ProfileListDTO getProfiles(int pageNumber, int pageSize) {
        logger.info("Trying to fetch all profiles for page number {} and page size {}", pageNumber, pageSize);

        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Set<ProfileDTO> profiles = profileRepository.findAll(pageable)
                .stream()
                .map(userMapper::map)
                .collect(Collectors.toSet());

        logger.info("Successfully fetched all profiles for page number {} and page size {}", pageNumber, pageSize);
        return new ProfileListDTO(pageNumber, pageSize, profiles);
    }

    @Override
    public ProfileDTO updateProfile(ProfileDTO profile, String userId) throws BadRequestException {
        logger.info("Updating profile with id: {}", profile.id());

        Profile foundProfile = profileRepository.findById(profile.id())
                .orElseThrow(() -> {
                    logger.warn("Profile with id {} not found when trying to update profile", profile.id());
                    return new NotFoundException("Profile with id " + profile.id() + " not found");
                });

        if (!userId.equalsIgnoreCase(String.valueOf(foundProfile.getUserId()))) {
            logger.warn("Profile with id {} have userId {} when trying to update profile for user with id {}", profile.id(), foundProfile.getUserId(), userId);
            throw new BadRequestException("The profile is not yours");
        }

        Profile updatedProfile = profileRepository.save(userMapper.map(profile));
        logger.info("Updated profile with id: {}", profile.id());
        return userMapper.map(updatedProfile);
    }
}
