package eu.joel_rollny.user_service.controllers;

import eu.joel_rollny.user_service.dto.ProfileDTO;
import eu.joel_rollny.user_service.dto.ProfileListDTO;
import eu.joel_rollny.user_service.dto.UpdateProfileDTO;
import eu.joel_rollny.user_service.services.ProfileService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static eu.joel_rollny.user_service.utils.ServiceUtils.PROFILES_ENDPOINT;
import static eu.joel_rollny.user_service.utils.ServiceUtils.userId;

/**
 * There is no POST mapping for creating a profile since a profile is created automatically by listening
 * for a USER_CREATED_EVENT. A USER_CREATED_EVENT is published by the AuthService when a new user register.
 */
@RestController
@Validated
@RequestMapping(PROFILES_ENDPOINT)
public class ProfileController {
    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/{profile_id}")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('SCOPE_api.read')")
    public ProfileDTO getProfile(@PathVariable("profile_id") Long id) {
        return profileService.getProfileById(id);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('SCOPE_api.read')")
    public ProfileListDTO getProfiles(
            @RequestParam(value = "pageNumber", defaultValue = "0") @Min(0) int pageNumber,
            @RequestParam(value = "pageSize", defaultValue = "15") @Min(1) @Max(100) int pageSize) {
        return profileService.getProfiles(pageNumber, pageSize);
    }

    @PutMapping
    @PreAuthorize("hasAuthority('SCOPE_api.write')")
    public ProfileDTO updateProfile(@RequestBody @Valid UpdateProfileDTO profile, @AuthenticationPrincipal Jwt jwt) {
        return profileService.updateProfile(profile, userId(jwt));
    }
}
