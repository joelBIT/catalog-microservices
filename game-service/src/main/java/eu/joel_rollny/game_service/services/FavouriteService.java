package eu.joel_rollny.game_service.services;

import eu.joel_rollny.game_service.dto.FavouriteDTO;

import java.util.List;

public interface FavouriteService {
    FavouriteDTO addFavourite(long userId, long gameId, long senderId);
    void deleteFavourite(long favouriteId, long senderId);
    FavouriteDTO getFavouriteById(long favouriteId, long senderId, boolean admin);
    List<FavouriteDTO> getFavourites(long userId, long senderId, boolean admin);
}