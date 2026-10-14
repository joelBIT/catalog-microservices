package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.dto.ProfileDTO;
import eu.joel_rollny.user_service.dto.ProfileListDTO;
import org.apache.coyote.BadRequestException;

public interface ProfileService {
    ProfileDTO getProfileById(long profileId);
    ProfileListDTO getProfiles(int pageNumber, int pageSize);
    ProfileDTO updateProfile(ProfileDTO updatedProfile, String userId) throws BadRequestException;
}
