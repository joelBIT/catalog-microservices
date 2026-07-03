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
public class PublisherServiceTests {

    @Mock
    private GameRepository gameRepository;

    @InjectMocks
    private PublisherServiceImpl publisherService;

    private final String COVERS_URL = "/covers-url/";
    private final GameMapper gameMapper = new GameMapper(COVERS_URL);
    private final Game game = new Game();

    @BeforeEach
    void setUp() {
        publisherService = new PublisherServiceImpl(gameRepository, gameMapper);
        game.setId(3L);
        game.setTitle("Turtles");
        game.setPublisher("Capcom Co., Ltd.");
        game.setDescription("Some old game");
    }

    @Test
    public void shouldReturnAllDistinctPublishers() {
        List<String> publishers = new ArrayList<>();
        publishers.add("Capcom");
        publishers.add("Konami");
        when(gameRepository.findDistinctPublishers()).thenReturn(publishers);

        List<String> result = publisherService.getPublishers();

        assertEquals(2, result.size());
        verify(gameRepository, times(1)).findDistinctPublishers();
    }

    @Test
    public void shouldReturnAllGamesByPublisher() {
        List<Game> games = new ArrayList<>();
        games.add(game);
        when(gameRepository.findByPublisher(game.getPublisher())).thenReturn(games);

        List<GameDTO> result = publisherService.getGamesByPublisher(game.getPublisher());

        assertEquals(1, result.size());
        verify(gameRepository, times(1)).findByPublisher(game.getPublisher());
    }
}