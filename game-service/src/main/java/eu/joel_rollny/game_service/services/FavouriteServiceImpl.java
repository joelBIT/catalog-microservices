package eu.joel_rollny.game_service.services;

import eu.joel_rollny.game_service.domain.Favourite;
import eu.joel_rollny.game_service.dto.FavouriteDTO;
import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.mappers.GameMapper;
import eu.joel_rollny.game_service.repositories.FavouriteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FavouriteServiceImpl implements FavouriteService {
    private final FavouriteRepository favouriteRepository;
    private final GameMapper gameMapper;
    private static final Logger logger = LoggerFactory.getLogger(FavouriteServiceImpl.class);

    public FavouriteServiceImpl(FavouriteRepository favouriteRepository, GameMapper gameMapper) {
        this.favouriteRepository = favouriteRepository;
        this.gameMapper = gameMapper;
    }

    @Override
    public FavouriteDTO addFavourite(long userId, int gameId) {
        logger.info("Adding game with id: {} as favourite for user with id: {}", gameId, userId);
        Favourite favourite = new Favourite();
        favourite.setUserId(userId);
        Favourite createdFavourite = favouriteRepository.save(favourite);
        logger.info("Added game with id: {} as favourite for user with id: {}", gameId, userId);
        GameDTO favouriteGame = gameMapper.map(createdFavourite.getGame());
        return new FavouriteDTO(Optional.ofNullable(createdFavourite.getId()), favouriteGame);
    }

    @Override
    public void deleteFavourite(long favouriteId) {
        logger.info("Deleting favourite with id: {}", favouriteId);
        favouriteRepository.deleteById(favouriteId);
        logger.info("Deleted favourite with id: {}", favouriteId);
    }

    @Override
    public List<GameDTO> getFavourites(long userId) {
        logger.info("Retrieving favourites for user with id: {}", userId);
        return List.of();
    }
}
