package eu.joel_rollny.game_service.services;

import eu.joel_rollny.game_service.domain.Game;
import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.mappers.GameMapper;
import eu.joel_rollny.game_service.repositories.GameRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CategoryServiceTests {

    @Mock
    private GameRepository gameRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private final String COVERS_URL = "/covers-url/";
    private final GameMapper gameMapper = new GameMapper(COVERS_URL);
    private final Game game = new Game();

    @BeforeEach
    void setUp() {
        categoryService = new CategoryServiceImpl(gameRepository, gameMapper);
        game.setId(3L);
        game.setDeveloper("Another");
        game.setPublisher("Capcom Co., Ltd.");
        game.setCategory("Action");
        game.setDescription("Some old game");
    }

    @Test
    public void shouldReturnAllDistinctCategories() {
        List<String> categories = new ArrayList<>();
        categories.add("Action");
        categories.add("Adventures");
        when(gameRepository.getCategories()).thenReturn(categories);

        List<String> result = categoryService.getCategories();

        assertEquals(2, result.size());
        verify(gameRepository, times(1)).getCategories();
    }

    @Test
    public void shouldReturnAllGamesByCategory() {
        List<Game> games = new ArrayList<>();
        games.add(game);
        when(gameRepository.findByCategoryIgnoreCase(game.getCategory())).thenReturn(games);

        List<GameDTO> result = categoryService.getGamesByCategory(game.getCategory());

        assertEquals(1, result.size());
        verify(gameRepository, times(1)).findByCategoryIgnoreCase(game.getCategory());
    }
}
