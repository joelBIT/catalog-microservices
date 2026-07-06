package eu.joel_rollny.game_service.services;

import eu.joel_rollny.game_service.dto.FavouriteDTO;
import eu.joel_rollny.game_service.dto.GameDTO;

import java.util.List;

public interface FavouriteService {
    FavouriteDTO addFavourite(long userId, long gameId);
    void deleteFavourite(long favouriteId);
    List<GameDTO> getFavourites(long userId);
}