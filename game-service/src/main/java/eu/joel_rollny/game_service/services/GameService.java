package eu.joel_rollny.game_service.services;

import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.dto.GameListDTO;

public interface GameService {
    GameDTO getGameById(long gameId);
    GameListDTO getGames(int pageNumber, int pageSize);
    GameDTO createGame(GameDTO game);
    GameDTO updateGame(GameDTO game);
}