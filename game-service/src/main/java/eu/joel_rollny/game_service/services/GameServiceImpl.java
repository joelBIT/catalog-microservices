package eu.joel_rollny.game_service.services;

import eu.joel_rollny.game_service.domain.Game;
import eu.joel_rollny.game_service.dto.CreateGameDTO;
import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.dto.GameListDTO;
import eu.joel_rollny.game_service.exceptions.NotFoundException;
import eu.joel_rollny.game_service.mappers.GameMapper;
import eu.joel_rollny.game_service.repositories.GameRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GameServiceImpl implements GameService {
    private final GameRepository gameRepository;
    private final GameMapper gameMapper;
    private static final Logger logger = LoggerFactory.getLogger(GameServiceImpl.class);

    public GameServiceImpl(GameRepository gameRepository, GameMapper gameMapper) {
        this.gameRepository = gameRepository;
        this.gameMapper = gameMapper;
    }

    @Override
    public GameDTO getGameById(long gameId) {
        GameDTO game = gameRepository.findById(gameId)
                .map(gameMapper::map)
                .orElseThrow(() -> {
                    logger.error("Game not found with id: {}", gameId);
                    return new NotFoundException("No game found for game id " + gameId);
                });

        logger.info("Successfully fetched game with id: {}", gameId);
        return game;
    }

    @Override
    public GameListDTO getGames(int pageNumber, int pageSize) {
        Page<Game> page = gameRepository.findAll(PageRequest.of(pageNumber, pageSize, Sort.by("id")));

        logger.info("Successfully fetched all games for page number {} and page size {}", pageNumber, pageSize);
        return new GameListDTO(
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getContent().stream().map(gameMapper::map).toList());
    }

    @Override
    @Transactional   // overrides the class-level readOnly = true
    public GameDTO createGame(CreateGameDTO game) {
        Game createdGame = gameRepository.save(gameMapper.map(game));
        logger.info("Created game with title: {}", game.title());
        return gameMapper.map(createdGame);
    }

    @Override
    @Transactional
    public GameDTO updateGame(GameDTO game) {
        Game existing = gameRepository.findById(game.id())
                .orElseThrow(() -> {
                    logger.warn("Game with id {} not found when trying to update game", game.id());
                    return new NotFoundException("Game with id " + game.id() + " not found");
                });

        gameMapper.update(existing, game);
        Game updatedGame = gameRepository.saveAndFlush(existing); // flush now so a unique-title violation fails inside this method

        logger.info("Updated game with id: {}", game.id());
        return gameMapper.map(updatedGame);
    }
}