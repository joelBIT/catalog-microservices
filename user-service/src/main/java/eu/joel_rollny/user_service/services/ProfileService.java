package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.dto.ProfileDTO;
import eu.joel_rollny.user_service.dto.ProfileListDTO;
import eu.joel_rollny.user_service.dto.UpdateProfileDTO;
import org.apache.coyote.BadRequestException;

public interface ProfileService {
    ProfileDTO getProfileById(long profileId);
    ProfileListDTO getProfiles(int pageNumber, int pageSize);
    ProfileDTO updateProfile(UpdateProfileDTO updatedProfile, String userId) throws BadRequestException;
}
