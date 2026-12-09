package eu.joel_rollny.game_service.services;

import eu.joel_rollny.game_service.domain.Game;
import eu.joel_rollny.game_service.domain.GameCategory;
import eu.joel_rollny.game_service.dto.CreateGameDTO;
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

import java.time.LocalDate;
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

    private final GameMapper gameMapper = new GameMapper("/covers/");
    private final LocalDate releaseDate = LocalDate.now();
    private final Game game = new Game();

    @BeforeEach
    void setUp() {
        gameService = new GameServiceImpl(gameRepository, gameMapper);

        game.setId(3L);
        game.setCategory("Action");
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

        assertEquals(game.getId(), result.id());
        assertEquals(game.getDescription(), result.description());
        assertEquals(game.getPlayers(), result.players());
        assertEquals(game.getTitle(), result.title());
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

    @Test
    public void shouldReturnCreatedGame() {
        when(gameRepository.save(any(Game.class))).thenReturn(game);

        CreateGameDTO gameDTO = new CreateGameDTO( "Mega Man", 1, "Capcom Co., Ltd.", "Another", "mega_man.jpg", "Some old game", false, GameCategory.ACTION, releaseDate);
        GameDTO result = gameService.createGame(gameDTO);

        assertNotNull(result);
        verify(gameRepository, times(1)).save(any(Game.class));
    }

    @Test
    public void shouldReturnUpdatedGame() {
        when(gameRepository.saveAndFlush(any(Game.class))).thenReturn(game);
        when(gameRepository.findById(game.getId())).thenReturn(Optional.of(game));

        GameDTO gameDTO = new GameDTO(3L, "Mega Man", 1, "Capcom Co., Ltd.", "Another", "mega_man.jpg", "Some old game", false, "Action", releaseDate);
        GameDTO result = gameService.updateGame(gameDTO);

        assertNotNull(result);
        verify(gameRepository, times(1)).saveAndFlush(any(Game.class));
    }
}