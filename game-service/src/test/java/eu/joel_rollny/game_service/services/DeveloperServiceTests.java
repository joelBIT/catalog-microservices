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
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
public class DeveloperServiceTests {

    @Mock
    private GameRepository gameRepository;

    @InjectMocks
    private DeveloperServiceImpl developerService;

    private final String COVERS_URL = "/covers-url/";
    private final GameMapper gameMapper = new GameMapper(COVERS_URL);
    private final Game game = new Game();

    @BeforeEach
    void setUp() {
        developerService = new DeveloperServiceImpl(gameRepository, gameMapper);
        game.setId(3L);
        game.setDeveloper("Another");
        game.setPublisher("Capcom Co., Ltd.");
        game.setDescription("Some old game");
    }

    @Test
    public void shouldReturnAllDistinctDevelopers() {
        List<String> developers = new ArrayList<>();
        developers.add("Capcom");
        developers.add("Konami");
        when(gameRepository.getDevelopers()).thenReturn(developers);

        List<String> result = developerService.getDevelopers();

        assertEquals(2, result.size());
        verify(gameRepository, times(1)).getDevelopers();
    }

    @Test
    public void shouldReturnAllGamesByDeveloper() {
        List<Game> games = new ArrayList<>();
        games.add(game);
        when(gameRepository.findByDeveloperIgnoreCase(game.getDeveloper())).thenReturn(games);

        List<GameDTO> result = developerService.getGamesByDeveloper(game.getDeveloper());

        assertEquals(1, result.size());
        verify(gameRepository, times(1)).findByDeveloperIgnoreCase(game.getDeveloper());
    }
}