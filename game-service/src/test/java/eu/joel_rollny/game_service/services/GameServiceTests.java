package eu.joel_rollny.game_service.services;

import eu.joel_rollny.game_service.domain.Company;
import eu.joel_rollny.game_service.domain.Game;
import eu.joel_rollny.game_service.domain.GameCategory;
import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.dto.GameListDTO;
import eu.joel_rollny.game_service.mappers.GameMapper;
import eu.joel_rollny.game_service.repositories.CompanyRepository;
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
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GameServiceTests {

    @Mock
    private GameRepository gameRepository;

    @Mock
    private CompanyRepository companyRepository;        // Is injected in GameMapper so do not remove

    @InjectMocks
    private GameServiceImpl gameService;

    @InjectMocks
    private GameMapper gameMapper;

    private final LocalDate releaseDate = LocalDate.now();
    private final Game game = new Game();

    @BeforeEach
    void setUp() {
        gameService = new GameServiceImpl(gameRepository, gameMapper);

        game.setId(3L);
        game.setCategory(GameCategory.ACTION);
        game.setTitle("Turtles");
        game.setDescription("Some old game");
        game.setDeveloper(new Company("Another", Collections.emptySet(), Collections.emptySet()));
        game.setPublisher(new Company("Capcom Co., Ltd.", Collections.emptySet(), Collections.emptySet()));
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

    @Test
    public void shouldReturnCreatedGame() {
        when(gameRepository.save(any(Game.class))).thenReturn(game);

        GameDTO gameDTO = new GameDTO(Optional.empty(), "Mega Man", 1, "Capcom Co., Ltd.", "Another", "mega_man.jpg", "Some old game", false, GameCategory.ACTION, releaseDate);
        GameDTO result = gameService.createGame(gameDTO);

        assertNotNull(result);
        verify(gameRepository, times(1)).save(any(Game.class));
    }

    @Test
    public void shouldReturnUpdatedGame() {
        when(gameRepository.save(any(Game.class))).thenReturn(game);

        GameDTO gameDTO = new GameDTO(Optional.of(3L), "Mega Man", 1, "Capcom Co., Ltd.", "Another", "mega_man.jpg", "Some old game", false, GameCategory.ACTION, releaseDate);
        GameDTO result = gameService.updateGame(gameDTO);

        assertNotNull(result);
        verify(gameRepository, times(1)).save(any(Game.class));
    }
}