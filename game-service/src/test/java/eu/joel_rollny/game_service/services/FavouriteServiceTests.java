package eu.joel_rollny.game_service.services;

import eu.joel_rollny.game_service.domain.Favourite;
import eu.joel_rollny.game_service.domain.Game;
import eu.joel_rollny.game_service.dto.*;
import eu.joel_rollny.game_service.mappers.GameMapper;
import eu.joel_rollny.game_service.repositories.FavouriteRepository;
import eu.joel_rollny.game_service.repositories.GameRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FavouriteServiceTests {

    @Mock
    private FavouriteRepository favouriteRepository;

    @Mock
    private GameRepository gameRepository;

    @InjectMocks
    private FavouriteServiceImpl favouriteService;

    private final GameMapper gameMapper = new GameMapper("/covers/");
    private final Game game = new Game();
    private Favourite favourite;
    private final long USER_ID = 55L;

    @BeforeEach
    void setUp() {
        favouriteService = new FavouriteServiceImpl(favouriteRepository, gameRepository, gameMapper);

        game.setId(3L);
        game.setCategory("Action");
        game.setTitle("Turtles");
        game.setDescription("Some old game");
        game.setDeveloper("Another");
        game.setPublisher("Capcom Co., Ltd.");
        game.setPlayers(1);
        game.setCover("turtles.jpg");

        favourite = new Favourite();
        favourite.setGame(game);
        favourite.setUserId(4L);
        favourite.setId(1L);
    }

    @Test
    public void shouldGetFavouriteDTOById() {
        when(favouriteRepository.findById(1L)).thenReturn(Optional.of(favourite));

        FavouriteDTO result = favouriteService.getFavouriteById(1L, USER_ID, true);
        assertNotNull(result);
        verify(favouriteRepository, times(1)).findById(1L);
    }

    @Test
    public void shouldReturnAllFavouritesForUser() {
        List<Favourite> favourites = new ArrayList<>();
        favourites.add(favourite);
        when(favouriteRepository.findByUserId(2L)).thenReturn(favourites);

        List<FavouriteDTO> result = favouriteService.getFavourites(2L, USER_ID, true);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(favouriteRepository, times(1)).findByUserId(2L);
    }

    @Test
    public void shouldReturnCreatedFavourite() {
        when(gameRepository.findById(game.getId())).thenReturn(Optional.of(game));
        when(favouriteRepository.save(any(Favourite.class))).thenReturn(favourite);

        FavouriteDTO result = favouriteService.addFavourite(favourite.getUserId(), game.getId().intValue(), favourite.getUserId());

        assertNotNull(result);
        assertEquals(favourite.getGame().getId(), game.getId());
        verify(favouriteRepository, times(1)).save(any(Favourite.class));
    }

    @Test
    public void shouldDeleteFavourite() {
        when(favouriteRepository.findById(favourite.getId())).thenReturn(Optional.of(favourite));

        favouriteService.deleteFavourite(favourite.getId(), favourite.getUserId());

        verify(favouriteRepository, times(1)).delete(favourite);
    }
}
