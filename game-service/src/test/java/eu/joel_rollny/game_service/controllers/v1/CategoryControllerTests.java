package eu.joel_rollny.game_service.controllers.v1;

import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.services.CategoryService;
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

import static org.mockito.Mockito.when;

@WebMvcTest(CategoryController.class)
@ExtendWith(MockitoExtension.class)
public class CategoryControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    private final String CATEGORIES_URL = "/api/v1/categories";
    private final LocalDate releaseDate = LocalDate.now();

    @Test
    public void shouldReturnAllCategories() throws Exception {
        List<String> categories = new ArrayList<>();
        categories.add("Action");
        categories.add("Adventure");
        when(categoryService.getCategories()).thenReturn(categories);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(CATEGORIES_URL)
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.size()", CoreMatchers
                        .is(categories.size())));
    }

    @Test
    public void shouldReturnAllGamesByCategory() throws Exception {
        GameDTO game = new GameDTO(3L, "Mega Man", 1, "Capcom Co., Ltd.", "Another", "mega_man.jpg", "Some old game", false, "Action", releaseDate);
        List<GameDTO> games = new ArrayList<>();
        games.add(game);
        when(categoryService.getGamesByCategory(game.category())).thenReturn(games);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(CATEGORIES_URL + "/{category}/games", game.category())
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.size()", CoreMatchers
                        .is(games.size())));
    }
}