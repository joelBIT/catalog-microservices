package eu.joel_rollny.game_service.services;

import eu.joel_rollny.game_service.domain.Favourite;
import eu.joel_rollny.game_service.dto.FavouriteDTO;
import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.exceptions.NotFoundException;
import eu.joel_rollny.game_service.mappers.GameMapper;
import eu.joel_rollny.game_service.repositories.FavouriteRepository;
import eu.joel_rollny.game_service.repositories.GameRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.InputMismatchException;
import java.util.List;

@Service
public class FavouriteServiceImpl implements FavouriteService {
    private final FavouriteRepository favouriteRepository;
    private final GameRepository gameRepository;
    private final GameMapper gameMapper;
    private static final Logger logger = LoggerFactory.getLogger(FavouriteServiceImpl.class);

    public FavouriteServiceImpl(FavouriteRepository favouriteRepository, GameRepository gameRepository, GameMapper gameMapper) {
        this.favouriteRepository = favouriteRepository;
        this.gameRepository = gameRepository;
        this.gameMapper = gameMapper;
    }

    @Override
    public FavouriteDTO addFavourite(long userId, long gameId, long senderId) {
        if (userId != senderId) {
            throw new InputMismatchException("A sender can only add a favourite to themselves");
        }

        Favourite favourite = new Favourite();
        favourite.setUserId(userId);
        favourite.setGame(gameRepository.getReferenceById(gameId));
        Favourite createdFavourite = favouriteRepository.save(favourite);
        logger.info("Added game with id: {} as favourite for user with id: {}", gameId, userId);

        GameDTO favouriteGame = gameMapper.map(createdFavourite.getGame());
        return new FavouriteDTO(createdFavourite.getId(), userId, favouriteGame);
    }

    @Override
    public void deleteFavourite(long favouriteId, long senderId) {
        Favourite favourite = favouriteRepository.findById(favouriteId)
                .orElseThrow(() -> {
                    logger.error("Favourite with id {} not found", favouriteId);
                    return new NotFoundException("No favourite found for favourite id " + favouriteId);
                });

        if (favourite.getUserId() != senderId) {
            throw new InputMismatchException("A sender can only delete their own favourites");
        }

        favouriteRepository.delete(favourite);
        logger.info("Deleted favourite with id: {}", favouriteId);
    }

    @Override
    public FavouriteDTO getFavouriteById(long favouriteId) {
        FavouriteDTO favourite = favouriteRepository.findById(favouriteId)
                .map(this::map)
                .orElseThrow(() -> {
                    logger.error("Favourite with id: {} not found", favouriteId);
                    return new NotFoundException("No favourite found for id " + favouriteId);
                });

        logger.info("Successfully fetched favourite with id: {}", favouriteId);
        return favourite;
    }

    @Override
    public List<FavouriteDTO> getFavourites(long userId) {
        logger.info("Retrieving favourites for user with id: {}", userId);
        return favouriteRepository.findByUserId(userId)
                .stream()
                .map(this::map)
                .toList();
    }

    private FavouriteDTO map(Favourite favourite) {
        return new FavouriteDTO(favourite.getId(), favourite.getUserId(), gameMapper.map(favourite.getGame()));
    }
}
