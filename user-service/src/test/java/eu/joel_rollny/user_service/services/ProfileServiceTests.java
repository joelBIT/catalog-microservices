package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.domain.Profile;
import eu.joel_rollny.user_service.dto.ProfileDTO;
import eu.joel_rollny.user_service.dto.ProfileListDTO;
import eu.joel_rollny.user_service.dto.UpdateProfileDTO;
import eu.joel_rollny.user_service.mappers.UserMapper;
import eu.joel_rollny.user_service.repositories.ProfileRepository;
import org.apache.coyote.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProfileServiceTests {

    @Mock
    private ProfileRepository profileRepository;

    @InjectMocks
    private ProfileServiceImpl profileService;

    private final UserMapper userMapper = new UserMapper();
    private final Profile profile = new Profile();
    private UpdateProfileDTO updateProfileDTO;

    @BeforeEach
    public void setup() {
        profileService = new ProfileServiceImpl(profileRepository, userMapper);

        profile.setBio("Long long bio");
        profile.setBirthDate(LocalDate.now());
        profile.setId(3L);
        profile.setUserId(67L);
        profile.setFirstName("Karl");
        profile.setLastName("Kurtz");
        profile.setPhone("+08429384");
        profile.setImageUri("http://nodomain/Profileimage.jpg");

        updateProfileDTO = new UpdateProfileDTO(3L, "Kurt", "Smith", "someImageUri", "+2834782364", "updated bio", LocalDate.now());

    }

    @Test
    public void shouldGetProfileDTOById() {
        when(profileRepository.findById(profile.getId())).thenReturn(Optional.of(profile));

        ProfileDTO result = profileService.getProfileById(profile.getId());

        assertEquals(profile.getId(), result.id());
        verify(profileRepository, times(1)).findById(profile.getId());
    }

    @Test
    public void shouldReturnAllProfilesForPageAndSize() {
        Page<Profile> page = mock(Page.class);
        when(profileRepository.findAll(any(Pageable.class))).thenReturn(page);

        ProfileListDTO result = profileService.getProfiles(1, 5);

        assertNotNull(result);
        verify(profileRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    public void shouldReturnUpdatedProfile() throws BadRequestException {
        when(profileRepository.save(any(Profile.class))).thenReturn(profile);
        when(profileRepository.findById(eq(profile.getId()))).thenReturn(Optional.of(profile));

        ProfileDTO result = profileService.updateProfile(updateProfileDTO, String.valueOf(profile.getUserId()));

        assertNotNull(result);
        verify(profileRepository, times(1)).save(any(Profile.class));
    }
}
