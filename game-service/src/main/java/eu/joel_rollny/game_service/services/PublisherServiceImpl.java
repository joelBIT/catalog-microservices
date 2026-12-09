package eu.joel_rollny.game_service.services;

import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.mappers.GameMapper;
import eu.joel_rollny.game_service.repositories.GameRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PublisherServiceImpl implements PublisherService {
    private final GameRepository gameRepository;
    private final GameMapper gameMapper;
    private static final Logger logger = LoggerFactory.getLogger(PublisherServiceImpl.class);

    public PublisherServiceImpl(GameRepository gameRepository, GameMapper gameMapper) {
        this.gameRepository = gameRepository;
        this.gameMapper = gameMapper;
    }

    @Override
    public List<String> getPublishers() {
        logger.info("Fetching all distinct publisher companies for all games");

        return gameRepository.getPublishers();
    }

    @Override
    public List<GameDTO> getGamesByPublisher(String publisherName) {
        logger.info("Fetching all games published by {}", publisherName);

        List<GameDTO> games = gameRepository.findByPublisherIgnoreCase(publisherName)
                .stream()
                .map(gameMapper::map)
                .toList();

        logger.info("Successfully fetched games published by: {}", publisherName);
        return games;
    }
}