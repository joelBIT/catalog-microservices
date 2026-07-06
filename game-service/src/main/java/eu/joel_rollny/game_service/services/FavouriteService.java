package eu.joel_rollny.game_service.services;

import eu.joel_rollny.game_service.dto.FavouriteDTO;

import java.util.List;

public interface FavouriteService {
    FavouriteDTO addFavourite(long userId, long gameId);
    void deleteFavourite(long favouriteId);
    FavouriteDTO getFavouriteById(long favouriteId);
    List<FavouriteDTO> getFavourites(long userId);
}