package eu.joel_rollny.game_service.controllers.v1;

import eu.joel_rollny.game_service.dto.CreateFavouriteDTO;
import eu.joel_rollny.game_service.dto.FavouriteDTO;
import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.services.FavouriteService;
import org.hamcrest.CoreMatchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static eu.joel_rollny.game_service.utils.GameUtils.FAVOURITES_ENDPOINT;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FavouriteControllerTests {

    @Mock
    private FavouriteService favouriteService;

    private FavouriteController controller;
    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final long USER_ID = 55L;
    private GameDTO gameDTO;
    private final LocalDate releaseDate = LocalDate.now();

    @BeforeEach
    void createGame() {
        controller = new FavouriteController(favouriteService);
        gameDTO = new GameDTO(3L, "Mega Man", 1, "Capcom Co., Ltd.", "Another", "mega_man.jpg", "Some old game", false, "Action", releaseDate);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                // resolves @AuthenticationPrincipal Jwt from the SecurityContextHolder
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @Test
    public void shouldRetrieveFavouritesForUser() throws Exception {
        List<FavouriteDTO> favourites = new ArrayList<>();
        favourites.add(new FavouriteDTO(1L, USER_ID, gameDTO));
        favourites.add(new FavouriteDTO(2L, USER_ID, gameDTO));
        when(favouriteService.getFavourites(3L)).thenReturn(favourites);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(FAVOURITES_ENDPOINT + "/user/{user_id}", 3)
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.size()", CoreMatchers
                        .is(favourites.size())));
    }

    @Test
    public void shouldReturnFavouriteById() throws Exception {
        when(favouriteService.getFavouriteById(2)).thenReturn(new FavouriteDTO(1L, USER_ID, gameDTO));

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(FAVOURITES_ENDPOINT + "/{id}", 2)
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id", CoreMatchers.is(1)));
    }

    @Test
    public void shouldReturnCreatedFavourite() throws Exception {
        authenticateWithSubject("2");

        CreateFavouriteDTO newFavourite = new CreateFavouriteDTO(4L, 1);
        FavouriteDTO favouriteDTO = new FavouriteDTO( 4L, USER_ID, gameDTO);
        when(favouriteService.addFavourite(4L, 1, 2)).thenReturn(favouriteDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.post(FAVOURITES_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newFavourite)));

        response.andExpect(MockMvcResultMatchers.status().isCreated());
        verify(favouriteService, times(1)).addFavourite(4L, 1L, 2L);
    }

    @Test
    public void shouldDeleteFavourite() throws Exception {
        authenticateWithSubject("2");

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.delete(FAVOURITES_ENDPOINT + "/{favourite_id}", 1)
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk());
        verify(favouriteService, times(1)).deleteFavourite(1, 2L);
    }

    /**
     * Puts a JWT with the given subject into the security context, like the resource server filter would.
     */
    private static void authenticateWithSubject(String subject) {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .subject(subject)
                .claim("scope", "api.write")
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
    }
}
