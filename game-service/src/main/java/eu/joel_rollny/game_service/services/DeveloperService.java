package eu.joel_rollny.game_service.services;

import eu.joel_rollny.game_service.dto.GameDTO;

import java.util.List;

public interface DeveloperService {
    List<String> getDevelopers();
    List<GameDTO> getGamesByDeveloper(String developerName);
}
