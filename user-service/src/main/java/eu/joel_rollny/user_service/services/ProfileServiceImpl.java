package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.domain.Profile;
import eu.joel_rollny.user_service.dto.ProfileDTO;
import eu.joel_rollny.user_service.dto.ProfileListDTO;
import eu.joel_rollny.user_service.dto.UpdateProfileDTO;
import eu.joel_rollny.user_service.exceptions.UserMismatchException;
import eu.joel_rollny.user_service.exceptions.NotFoundException;
import eu.joel_rollny.user_service.mappers.UserMapper;
import eu.joel_rollny.user_service.repositories.ProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
        Page<Profile> page = profileRepository.findAll(PageRequest.of(pageNumber, pageSize, Sort.by("id")));

        logger.info("Successfully fetched all profiles for page number {} and page size {}", pageNumber, pageSize);
        return new ProfileListDTO(
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getContent().stream().map(userMapper::map).toList());
    }

    @Override
    public ProfileDTO updateProfile(UpdateProfileDTO profile, long userId) {
        Profile foundProfile = profileRepository.findById(profile.id())
                .orElseThrow(() -> {
                    logger.warn("Profile with id {} not found when trying to update profile", profile.id());
                    return new NotFoundException("Profile with id " + profile.id() + " not found");
                });

        if (foundProfile.getUserId() != userId) {
            throw new UserMismatchException("The profile owner does not match the request user");
        }

        Profile updatedProfile = profileRepository.save(updateProfile(foundProfile, profile));
        logger.info("Updated profile with id: {}", profile.id());
        return userMapper.map(updatedProfile);
    }

    /**
     * Add the fields that a user is allowed to update in their profile.
     */
    private Profile updateProfile(Profile foundProfile, UpdateProfileDTO profile) {
        foundProfile.setBio(profile.bio());
        foundProfile.setBirthDate(profile.birthDate());
        foundProfile.setFirstName(profile.firstName());
        foundProfile.setImageUri(profile.imageUri());
        foundProfile.setLastName(profile.lastName());
        foundProfile.setPhone(profile.phone());

        return foundProfile;
    }
}
