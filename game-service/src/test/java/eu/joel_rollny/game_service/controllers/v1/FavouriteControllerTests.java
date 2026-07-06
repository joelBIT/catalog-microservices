package eu.joel_rollny.game_service.controllers.v1;

import eu.joel_rollny.game_service.domain.GameCategory;
import eu.joel_rollny.game_service.dto.CreateFavouriteDTO;
import eu.joel_rollny.game_service.dto.FavouriteDTO;
import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.services.FavouriteService;
import org.hamcrest.CoreMatchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

@WebMvcTest(FavouriteController.class)
@ExtendWith(MockitoExtension.class)
public class FavouriteControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FavouriteService favouriteService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String FAVOURITES_URL = "/api/v1/favourites";
    private GameDTO gameDTO;
    private final LocalDate releaseDate = LocalDate.now();

    @BeforeEach
    void createGame() {
        gameDTO = new GameDTO(3L, "Mega Man", 1, "Capcom Co., Ltd.", "Another", "mega_man.jpg", "Some old game", false, GameCategory.ACTION, releaseDate);
    }

    @Test
    public void shouldRetrieveFavouritesForUser() throws Exception {
        List<FavouriteDTO> favourites = new ArrayList<>();
        favourites.add(new FavouriteDTO(1L, gameDTO));
        favourites.add(new FavouriteDTO(2L, gameDTO));
        when(favouriteService.getFavourites(3L)).thenReturn(favourites);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(FAVOURITES_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .param("userId", "3"));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.size()", CoreMatchers
                        .is(favourites.size())));
    }

    @Test
    public void shouldReturnFavouriteById() throws Exception {
        when(favouriteService.getFavouriteById(2)).thenReturn(new FavouriteDTO(1L, gameDTO));

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(FAVOURITES_URL + "/{id}", 2)
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id", CoreMatchers.is(1)));
    }

    @Test
    public void shouldReturnCreatedFavourite() throws Exception {
        CreateFavouriteDTO newFavourite = new CreateFavouriteDTO(4L, 1);
        FavouriteDTO favouriteDTO = new FavouriteDTO( 4L, gameDTO);
        when(favouriteService.addFavourite(4L, 1)).thenReturn(favouriteDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.post(FAVOURITES_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newFavourite)));

        response.andExpect(MockMvcResultMatchers.status().isCreated());
        verify(favouriteService, times(1)).addFavourite(4L, 1L);
    }

    @Test
    public void shouldDeleteFavourite() throws Exception {
        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.delete(FAVOURITES_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .param("favouriteId", "1"));

        response.andExpect(MockMvcResultMatchers.status().isOk());
        verify(favouriteService, times(1)).deleteFavourite(1);
    }
}
