package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.dto.ProfileDTO;

public interface ProfileService {
    ProfileDTO getProfileById(long profileId);
    ProfileDTO updateProfile(ProfileDTO updatedProfile);
}
