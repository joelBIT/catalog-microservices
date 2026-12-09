package eu.joel_rollny.user_service.controllers;

import eu.joel_rollny.user_service.configs.SecurityConfig;
import eu.joel_rollny.user_service.dto.AddressDTO;
import eu.joel_rollny.user_service.dto.UpdateAddressDTO;
import eu.joel_rollny.user_service.services.AddressService;
import org.hamcrest.CoreMatchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import static eu.joel_rollny.user_service.utils.ServiceUtils.ADDRESSES_ENDPOINT;
import static eu.joel_rollny.user_service.utils.ServiceUtils.authenticateWithSubject;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@ExtendWith(MockitoExtension.class)
@Import(SecurityConfig.class)
public class AddressControllerTests {

    @Mock
    private AddressService addressService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private AddressDTO addressDTO;
    private UpdateAddressDTO updateAddressDTO;
    private MockMvc mockMvc;

    @BeforeEach
    void createAddress() {
        addressDTO = new AddressDTO(1L, 3L, "Mean streets", "123 45", "Cologne", "Germany");
        updateAddressDTO = new UpdateAddressDTO(1L, "Mean streets", "123 45", "Cologne", "Germany");
        mockMvc = MockMvcBuilders.standaloneSetup(new AddressController(addressService))
                // resolves @AuthenticationPrincipal Jwt from the SecurityContextHolder
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @Test
    public void shouldReturnAddressById() throws Exception {
        authenticateWithSubject(addressDTO.userId() + "");
        when(addressService.getAddressById(addressDTO.id())).thenReturn(addressDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(ADDRESSES_ENDPOINT + "/{id}", addressDTO.id())
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id", CoreMatchers.is((int) addressDTO.id())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.street", CoreMatchers.is(addressDTO.street())));
        verify(addressService, times(1)).getAddressById(addressDTO.id());
    }

    @Test
    public void shouldReturnUpdatedAddress() throws Exception {
        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.put(ADDRESSES_ENDPOINT)
                .with(jwt().jwt(j -> j.subject(String.valueOf(addressDTO.userId())).claim("scope", "api.write")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateAddressDTO)));

        response.andExpect(MockMvcResultMatchers.status().isOk());
        verify(addressService, times(1)).updateAddress(eq(updateAddressDTO), eq(addressDTO.userId()));
    }
}
