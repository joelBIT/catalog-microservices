package eu.joel_rollny.game_service.services;

import eu.joel_rollny.game_service.domain.Favourite;
import eu.joel_rollny.game_service.domain.Game;
import eu.joel_rollny.game_service.dto.FavouriteDTO;
import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.exceptions.NotFoundException;
import eu.joel_rollny.game_service.exceptions.UserMismatchException;
import eu.joel_rollny.game_service.mappers.GameMapper;
import eu.joel_rollny.game_service.repositories.FavouriteRepository;
import eu.joel_rollny.game_service.repositories.GameRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    @Transactional
    public FavouriteDTO addFavourite(long userId, long gameId, long senderId) {
        if (userId != senderId) {
            throw new UserMismatchException("A sender can only add a favourite to themselves");
        }

        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> {
                    logger.error("Game with id {} not found", gameId);
                    return new NotFoundException("No game found for game id " + gameId);
                });

        Favourite favourite = new Favourite();
        favourite.setUserId(userId);
        favourite.setGame(game);
        Favourite createdFavourite = favouriteRepository.save(favourite);
        logger.info("Added game with id: {} as favourite for user with id: {}", gameId, userId);

        GameDTO favouriteGame = gameMapper.map(createdFavourite.getGame());
        return new FavouriteDTO(createdFavourite.getId(), userId, favouriteGame);
    }

    @Override
    @Transactional
    public void deleteFavourite(long favouriteId, long senderId) {
        Favourite favourite = favouriteRepository.findById(favouriteId)
                .orElseThrow(() -> {
                    logger.error("Favourite with id {} not found", favouriteId);
                    return new NotFoundException("No favourite found for favourite id " + favouriteId);
                });

        if (favourite.getUserId() != senderId) {
            throw new UserMismatchException("A sender can only delete their own favourites");
        }

        favouriteRepository.delete(favourite);
        logger.info("Deleted favourite with id: {}", favouriteId);
    }

    @Override
    @Transactional(readOnly = true)
    public FavouriteDTO getFavouriteById(long favouriteId, long senderId, boolean admin) {
        Favourite favourite = favouriteRepository.findById(favouriteId)
                .orElseThrow(() -> {
                    logger.error("Favourite with id: {} not found", favouriteId);
                    return new NotFoundException("No favourite found for id " + favouriteId);
                });

        if (!admin && favourite.getUserId() != senderId) {
            // Same response as a missing id, so callers cannot probe which ids exist.
            logger.warn("User {} tried to read favourite {} owned by another user", senderId, favouriteId);
            throw new NotFoundException("No favourite found for id " + favouriteId);
        }

        logger.info("Successfully fetched favourite with id: {}", favouriteId);
        return map(favourite);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FavouriteDTO> getFavourites(long userId, long senderId, boolean admin) {
        if (!admin && userId != senderId) {
            throw new UserMismatchException("A user can only read their own favourites");
        }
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
