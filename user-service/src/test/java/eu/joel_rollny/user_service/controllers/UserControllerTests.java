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

import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.Mockito.*;

@WebMvcTest(UserController.class)
@ExtendWith(MockitoExtension.class)
@Import(SecurityConfig.class)
public class UserControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private final String USERS_URL = "/api/v1/users";
    private UserDTO userDTO;
    private AddressDTO addressDTO;
    private ProfileDTO profileDTO;

    @BeforeEach
    void createUser() {
        profileDTO = new ProfileDTO(1L, 3L, "Kurt", "Smith", "someImageUri", "+2834782364", "long bio", LocalDate.now());
        addressDTO = new AddressDTO(1L, 3L, "Mean streets", "123 45", "Cologne", "Germany");
        userDTO = new UserDTO(1L, 3L, "tester@gmail.com", "Tester", "Admin", addressDTO, profileDTO);
    }

    @Test
    public void shouldReturnUserById() throws Exception {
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
}
