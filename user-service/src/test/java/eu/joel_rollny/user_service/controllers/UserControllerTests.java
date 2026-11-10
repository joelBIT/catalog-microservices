package eu.joel_rollny.user_service.controllers;

import eu.joel_rollny.user_service.configs.SecurityConfig;
import eu.joel_rollny.user_service.dto.AddressDTO;
import eu.joel_rollny.user_service.dto.ProfileDTO;
import eu.joel_rollny.user_service.dto.UserDTO;
import eu.joel_rollny.user_service.dto.UserListDTO;
import eu.joel_rollny.user_service.services.UserService;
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

import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@Import(SecurityConfig.class)
public class UserControllerTests {

    @Mock
    private UserService userService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private final String USERS_URL = "/api/v1/users";
    private UserDTO userDTO;
    private AddressDTO addressDTO;
    private ProfileDTO profileDTO;
    private MockMvc mockMvc;

    @BeforeEach
    void createUser() {
        profileDTO = new ProfileDTO(1L, 3L, "Kurt", "Smith", "someImageUri", "+2834782364", "long bio", LocalDate.now());
        addressDTO = new AddressDTO(1L, 3L, "Mean streets", "123 45", "Cologne", "Germany");
        userDTO = new UserDTO(1L, 3L, "tester@gmail.com", "Tester", "Admin", addressDTO, profileDTO);
        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userService))
                // resolves @AuthenticationPrincipal Jwt from the SecurityContextHolder
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @Test
    public void shouldReturnUserById() throws Exception {
        authenticateWithSubject(userDTO.userId() + "");
        when(userService.getUserById(userDTO.id())).thenReturn(userDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(USERS_URL + "/{id}", userDTO.id())
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id", CoreMatchers.is((int) userDTO.id())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.email", CoreMatchers.is(userDTO.email())));
        verify(userService, times(1)).getUserById(userDTO.id());
    }

    @Test
    public void shouldReturnAddressByUserId() throws Exception {
        authenticateWithSubject(userDTO.userId() + "");
        when(userService.getAddressByUserId(userDTO.id())).thenReturn(addressDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(USERS_URL + "/{id}/address", userDTO.id())
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id", CoreMatchers.is((int) addressDTO.id())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.city", CoreMatchers.is(addressDTO.city())));
        verify(userService, times(1)).getAddressByUserId(userDTO.id());
    }

    @Test
    public void shouldReturnProfileByUserId() throws Exception {
        authenticateWithSubject(userDTO.userId() + "");
        when(userService.getProfileByUserId(userDTO.id())).thenReturn(profileDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(USERS_URL + "/{id}/profile", userDTO.id())
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id", CoreMatchers.is((int) profileDTO.id())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.firstName", CoreMatchers.is(profileDTO.firstName())));
        verify(userService, times(1)).getProfileByUserId(userDTO.id());
    }

    @Test
    public void shouldReturnAllUsersForPageAndSize() throws Exception {
        authenticateWithSubject(userDTO.userId() + "");
        UserListDTO userListDTO = new UserListDTO(1, 5, Collections.singletonList(userDTO));
        when(userService.getUsers(1, 5)).thenReturn(userListDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(USERS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .param("pageNumber", "1")
                .param("pageSize", "5"));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.pageNumber", CoreMatchers.is(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.pageSize", CoreMatchers.is(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.users.size()", CoreMatchers.is(userListDTO.users().size())));
        verify(userService, times(1)).getUsers(1, 5);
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
