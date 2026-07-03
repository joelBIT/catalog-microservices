package eu.joel_rollny.game_service.controllers.v1;

import eu.joel_rollny.game_service.domain.GameCategory;
import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.services.PublisherService;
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

@WebMvcTest(PublisherController.class)
@ExtendWith(MockitoExtension.class)
public class PublisherControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PublisherService publisherService;

    private final String PUBLISHERS_URL = "/api/v1/publishers";
    private final LocalDate releaseDate = LocalDate.now();

    @Test
    public void shouldReturnAllPublishers() throws Exception {
        List<String> publishers = new ArrayList<>();
        publishers.add("Capcom");
        publishers.add("Konami");
        when(publisherService.getPublishers()).thenReturn(publishers);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(PUBLISHERS_URL)
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.size()", CoreMatchers
                        .is(2)));
    }

    @Test
    public void shouldReturnAllGamesByPublisher() throws Exception {
        GameDTO game = new GameDTO(Optional.of(3L), "Mega Man", 1, "Capcom Co., Ltd.", "Another", "mega_man.jpg", "Some old game", false, GameCategory.ACTION, releaseDate);
        List<GameDTO> games = new ArrayList<>();
        games.add(game);
        when(publisherService.getGamesByPublisher(game.getPublisher())).thenReturn(games);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(PUBLISHERS_URL + "/{publisher}/games", game.getPublisher())
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.size()", CoreMatchers
                        .is(1)));
    }
}