package eu.joel_rollny.game_service.controllers.v1;

import eu.joel_rollny.game_service.domain.GameCategory;
import org.hamcrest.CoreMatchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@WebMvcTest(CategoryController.class)
@ExtendWith(MockitoExtension.class)
public class CategoryControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void shouldReturnAllCategories() throws Exception {
        String CATEGORIES_URL = "/api/v1/categories";
        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(CATEGORIES_URL)
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.size()", CoreMatchers
                        .is(GameCategory.values().length)));
    }
}