package eu.joel_rollny.user_service.controllers;

import eu.joel_rollny.user_service.configs.SecurityConfig;
import eu.joel_rollny.user_service.dto.AddressDTO;
import eu.joel_rollny.user_service.services.AddressService;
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

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@WebMvcTest(AddressController.class)
@ExtendWith(MockitoExtension.class)
@Import(SecurityConfig.class)
public class AddressControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AddressService addressService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String ADDRESSES_URL = "/api/v1/addresses";
    private AddressDTO addressDTO;

    @BeforeEach
    void createAddress() {
        addressDTO = new AddressDTO(1L, 3L, "Mean streets", "123 45", "Cologne", "Germany");
    }

    @Test
    public void shouldReturnAddressById() throws Exception {
        when(addressService.getAddressById(addressDTO.id())).thenReturn(addressDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(ADDRESSES_URL + "/{id}", addressDTO.id())
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id", CoreMatchers.is((int) addressDTO.id())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.street", CoreMatchers.is(addressDTO.street())));
        verify(addressService, times(1)).getAddressById(addressDTO.id());
    }

    @Test
    public void shouldReturnUpdatedAddress() throws Exception {
        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.put(ADDRESSES_URL)
                .with(jwt().jwt(j -> j.subject(String.valueOf(addressDTO.userId())).claim("scope", "api.write")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addressDTO)));

        response.andExpect(MockMvcResultMatchers.status().isOk());
        verify(addressService, times(1)).updateAddress(eq(addressDTO), any());
    }
}
