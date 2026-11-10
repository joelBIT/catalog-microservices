package eu.joel_rollny.user_service.controllers;

import eu.joel_rollny.user_service.configs.SecurityConfig;
import eu.joel_rollny.user_service.dto.*;
import eu.joel_rollny.user_service.services.ProfileService;
import org.hamcrest.CoreMatchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@ExtendWith(MockitoExtension.class)
@Import(SecurityConfig.class)
public class ProfileControllerTests {

    @Mock
    private ProfileService profileService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String PROFILES_URL = "/api/v1/profiles";
    private ProfileDTO profileDTO;
    private UpdateProfileDTO updateProfileDTO;
    private MockMvc mockMvc;

    @BeforeEach
    void createProfile() {
        profileDTO = new ProfileDTO(1L, 3L, "Kurt", "Smith", "someImageUri", "+2834782364", "long bio", LocalDate.ofYearDay(2015, 1));
        updateProfileDTO = new UpdateProfileDTO(1L, "Kurt", "Smith", "someImageUri", "+2834782364", "updated bio", LocalDate.ofYearDay(2015, 1));
        mockMvc = MockMvcBuilders.standaloneSetup(new ProfileController(profileService))
                // resolves @AuthenticationPrincipal Jwt from the SecurityContextHolder
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @Test
    public void shouldReturnProfileById() throws Exception {
        authenticateWithSubject(profileDTO.userId() + "");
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
        authenticateWithSubject(profileDTO.userId() + "");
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
        authenticateWithSubject(profileDTO.userId() + "");
        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.put(PROFILES_URL)
                .with(jwt().jwt(j -> j.subject(String.valueOf(profileDTO.userId())).claim("scope", "api.write")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateProfileDTO)));

        response.andExpect(MockMvcResultMatchers.status().isOk());
        verify(profileService, times(1)).updateProfile(eq(updateProfileDTO), any());
    }

    /**
     * Puts a JWT with the given subject into the security context, like the resource server filter would.
     */
    private static void authenticateWithSubject(String subject) {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .subject(subject)
                .claim("scope", "api.read")
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
    }
}
