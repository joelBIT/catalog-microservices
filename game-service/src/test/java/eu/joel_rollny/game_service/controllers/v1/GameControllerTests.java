package eu.joel_rollny.game_service.controllers.v1;

import eu.joel_rollny.game_service.domain.GameCategory;
import eu.joel_rollny.game_service.dto.CreateGameDTO;
import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.dto.GameListDTO;
import eu.joel_rollny.game_service.services.GameService;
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
import java.util.Collections;

import static eu.joel_rollny.game_service.utils.GameUtils.GAMES_ENDPOINT;
import static org.mockito.Mockito.*;

@WebMvcTest(GameController.class)
@ExtendWith(MockitoExtension.class)
public class GameControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GameService gameService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private GameDTO gameDTO;
    private final LocalDate releaseDate = LocalDate.now();

    @BeforeEach
    void createGame() {
        gameDTO = new GameDTO(3L, "Mega Man", 1, "Capcom Co., Ltd.", "Another", "mega_man.jpg", "Some old game", false, "Action", releaseDate);
    }

    @Test
    public void shouldRetrieveGamesForPageNumberAndPageSize() throws Exception {
        GameListDTO gameListDTO = new GameListDTO(1, 10, 1, 10, Collections.singletonList(gameDTO));
        when(gameService.getGames(1, 10)).thenReturn(gameListDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(GAMES_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .param("pageNumber", "1")
                .param("pageSize", "10"));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.games.size()", CoreMatchers
                        .is(gameListDTO.games().size())));
        verify(gameService, times(1)).getGames(1, 10);
    }

    @Test
    public void shouldReturnGameById() throws Exception {
        when(gameService.getGameById(2)).thenReturn(gameDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(GAMES_ENDPOINT + "/{id}", 2)
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.title", CoreMatchers.is(gameDTO.title())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.description", CoreMatchers.is(gameDTO.description())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.category", CoreMatchers.is(gameDTO.category())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.cover", CoreMatchers.is(gameDTO.cover())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.developer", CoreMatchers.is(gameDTO.developer())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.publisher", CoreMatchers.is(gameDTO.publisher())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.players", CoreMatchers.is(gameDTO.players())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.releaseDate", CoreMatchers.is(gameDTO.releaseDate().toString())));
    }

    @Test
    public void shouldReturnCreatedGame() throws Exception {
        CreateGameDTO newGame = new CreateGameDTO( "Mega Man", 1, "Capcom Co., Ltd.", "Another", "mega_man.jpg", "Some old game", false, GameCategory.ACTION, releaseDate);
        when(gameService.createGame(newGame)).thenReturn(gameDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.post(GAMES_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(gameDTO)));

        response.andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id", CoreMatchers.is((int) gameDTO.id())));
        verify(gameService, times(1)).createGame(newGame);
    }

    @Test
    public void shouldReturnUpdatedGame() throws Exception {
        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.put(GAMES_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(gameDTO)));

        response.andExpect(MockMvcResultMatchers.status().isOk());
        verify(gameService, times(1)).updateGame(gameDTO);
    }
}