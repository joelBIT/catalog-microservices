package eu.joel_rollny.game_service.controllers.v1;

import eu.joel_rollny.game_service.domain.GameCategory;
import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.services.DeveloperService;
import org.hamcrest.CoreMatchers;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;

@WebMvcTest(DeveloperController.class)
@ExtendWith(MockitoExtension.class)
public class DeveloperControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeveloperService developerService;

    private final String DEVELOPERS_URL = "/api/v1/developers";
    private final LocalDate releaseDate = LocalDate.now();

    @Test
    public void shouldReturnAllDevelopers() throws Exception {
        List<String> developers = new ArrayList<>();
        developers.add("Capcom");
        developers.add("Konami");
        when(developerService.getDevelopers()).thenReturn(developers);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(DEVELOPERS_URL)
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.size()", CoreMatchers
                        .is(2)));
    }

    @Test
    public void shouldReturnAllGamesByDeveloper() throws Exception {
        GameDTO game = new GameDTO(Optional.of(3L), "Mega Man", 1, "Capcom Co., Ltd.", "Another", "mega_man.jpg", "Some old game", false, GameCategory.ACTION, releaseDate);
        List<GameDTO> games = new ArrayList<>();
        games.add(game);
        when(developerService.getGamesByDeveloper(game.getDeveloper())).thenReturn(games);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(DEVELOPERS_URL + "/{developer}/games", game.getDeveloper())
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.size()", CoreMatchers
                        .is(1)));
    }
}