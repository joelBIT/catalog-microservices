package eu.joel_rollny.game_service.services;

import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.mappers.GameMapper;
import eu.joel_rollny.game_service.repositories.CompanyRepository;
import eu.joel_rollny.game_service.repositories.GameRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {
    private final GameRepository gameRepository;
    private final CompanyRepository companyRepository;
    private final GameMapper gameMapper;
    private static final Logger logger = LoggerFactory.getLogger(DeveloperServiceImpl.class);

    public DeveloperServiceImpl(GameRepository gameRepository, CompanyRepository companyRepository, GameMapper gameMapper) {
        this.gameRepository = gameRepository;
        this.companyRepository = companyRepository;
        this.gameMapper = gameMapper;
    }

    @Override
    public List<String> getDevelopers() {
        logger.info("Fetching all distinct developer companies for all games");

        return companyRepository.getDevelopers();
    }

    @Override
    public List<GameDTO> getGamesByDeveloper(String developerName) {
        logger.info("Fetching all games developed by {}", developerName);

        List<GameDTO> games = gameRepository.findByDeveloperName(developerName)
                .stream()
                .map(gameMapper::map)
                .toList();

        logger.info("Successfully fetched games developed by: {}", developerName);
        return games;
    }
}
