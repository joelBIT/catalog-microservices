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
public class CategoryServiceImpl implements CategoryService {
    private final GameRepository gameRepository;
    private final GameMapper gameMapper;
    private static final Logger logger = LoggerFactory.getLogger(CategoryServiceImpl.class);

    public CategoryServiceImpl(GameRepository gameRepository, GameMapper gameMapper) {
        this.gameRepository = gameRepository;
        this.gameMapper = gameMapper;
    }

    @Override
    public List<String> getCategories() {
        logger.info("Fetching all distinct categories for all games");

        return gameRepository.getCategories();
    }

    @Override
    public List<GameDTO> getGamesByCategory(String category) {
        logger.info("Fetching all games by category {}", category);

        List<GameDTO> games = gameRepository.findByCategoryIgnoreCase(category)
                .stream()
                .map(gameMapper::map)
                .toList();

        logger.info("Found {} games for category {}", games.size(), category);
        return games;
    }
}
