package eu.joel_rollny.user_service.controllers;

import eu.joel_rollny.user_service.configs.SecurityConfig;
import eu.joel_rollny.user_service.dto.*;
import eu.joel_rollny.user_service.services.ProfileService;
import org.hamcrest.CoreMatchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@WebMvcTest(ProfileController.class)
@ExtendWith(MockitoExtension.class)
@Import(SecurityConfig.class)
public class ProfileControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProfileService profileService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String PROFILES_URL = "/api/v1/profiles";
    private ProfileDTO profileDTO;
    private UpdateProfileDTO updateProfileDTO;

    @BeforeEach
    void createProfile() {
        profileDTO = new ProfileDTO(1L, 3L, "Kurt", "Smith", "someImageUri", "+2834782364", "long bio", LocalDate.ofYearDay(2015, 1));
        updateProfileDTO = new UpdateProfileDTO(1L, "Kurt", "Smith", "someImageUri", "+2834782364", "updated bio", LocalDate.ofYearDay(2015, 1));
    }

    @Test
    public void shouldReturnProfileById() throws Exception {
        when(profileService.getProfileById(profileDTO.id())).thenReturn(profileDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(PROFILES_URL + "/{id}", profileDTO.id())
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id", CoreMatchers.is((int) profileDTO.id())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.firstName", CoreMatchers.is(profileDTO.firstName())));
        verify(profileService, times(1)).getProfileById(profileDTO.id());
    }

    @Test
    public void shouldReturnAllProfilesForPageAndSize() throws Exception {
        ProfileListDTO profileListDTO = new ProfileListDTO(1, 5, Collections.singletonList(profileDTO));
        when(profileService.getProfiles(1, 5)).thenReturn(profileListDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(PROFILES_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .param("pageNumber", "1")
                .param("pageSize", "5"));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.pageNumber", CoreMatchers.is(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.pageSize", CoreMatchers.is(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.profiles.size()", CoreMatchers.is(profileListDTO.profiles().size())));
        verify(profileService, times(1)).getProfiles(1, 5);
    }

    @Test
    public void shouldReturnUpdatedProfile() throws Exception {
        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.put(PROFILES_URL)
                .with(jwt().jwt(j -> j.subject(String.valueOf(profileDTO.userId())).claim("scope", "api.write")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateProfileDTO)));

        response.andExpect(MockMvcResultMatchers.status().isOk());
        verify(profileService, times(1)).updateProfile(eq(updateProfileDTO), any());
    }
}
