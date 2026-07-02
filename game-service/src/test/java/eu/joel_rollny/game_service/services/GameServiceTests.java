package eu.joel_rollny.game_service.services;

import eu.joel_rollny.game_service.domain.Game;
import eu.joel_rollny.game_service.domain.GameCategory;
import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.dto.GameListDTO;
import eu.joel_rollny.game_service.mappers.GameMapper;
import eu.joel_rollny.game_service.repositories.GameRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GameServiceTests {

    @Mock
    private GameRepository gameRepository;

    @InjectMocks
    private GameServiceImpl gameService;

    private final String COVERS_URL = "/covers-url/";
    private final GameMapper gameMapper = new GameMapper(COVERS_URL);

    private Game game;

    @BeforeEach
    void setUp() {
        gameService = new GameServiceImpl(gameRepository, gameMapper);

        game = new Game();
        game.setId(3L);
        game.setCategory(GameCategory.ACTION);
        game.setTitle("Turtles");
        game.setDescription("Some old game");
        game.setDeveloper("Another");
        game.setPublisher("Capcom Co., Ltd.");
        game.setPlayers(1);
        game.setCover("turtles.jpg");
    }

    @Test
    public void shouldGetGameDTOById() {
        when(gameRepository.findById(game.getId())).thenReturn(Optional.of(game));

        GameDTO result = gameService.getGameById(game.getId());

        assertEquals(game.getId(), result.getId());
        assertEquals(game.getDescription(), result.getDescription());
        assertEquals(game.getPlayers(), result.getPlayers());
        assertEquals(game.getTitle(), result.getTitle());
        verify(gameRepository, times(1)).findById(game.getId());
    }

    @Test
    public void shouldReturnAllGamesForPageAndSize() {
        Page<Game> page = mock(Page.class);
        when(gameRepository.findAll(any(Pageable.class))).thenReturn(page);

        GameListDTO result = gameService.getGames(1, 5);

        assertNotNull(result);
        verify(gameRepository, times(1)).findAll(any(Pageable.class));
    }
}