package eu.joel_rollny.game_service.controllers.v1;

import eu.joel_rollny.game_service.dto.CreateFavouriteDTO;
import eu.joel_rollny.game_service.dto.FavouriteDTO;
import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.services.FavouriteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/favourites")
public class FavouriteController {
    private final FavouriteService favouriteService;

    public FavouriteController(FavouriteService favouriteService) {
        this.favouriteService = favouriteService;
    }

    @GetMapping
    public List<GameDTO> getFavourites(@RequestParam(value = "userId") long userId) {
        return favouriteService.getFavourites(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FavouriteDTO createFavourite(@RequestBody CreateFavouriteDTO favourite) {
        return favouriteService.addFavourite(favourite.userId(), favourite.gameId());
    }

    @DeleteMapping
    public void deleteFavourite(@RequestParam(value = "favouriteId") long favouriteId) {
        favouriteService.deleteFavourite(favouriteId);
    }
}
