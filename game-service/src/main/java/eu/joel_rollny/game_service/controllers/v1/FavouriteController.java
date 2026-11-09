package eu.joel_rollny.game_service.controllers.v1;

import eu.joel_rollny.game_service.dto.CreateFavouriteDTO;
import eu.joel_rollny.game_service.dto.FavouriteDTO;
import eu.joel_rollny.game_service.services.FavouriteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Handles collections of games (i.e., games a user has marked as "favourite").
 */
@RestController
@Validated
@RequestMapping("/api/v1/favourites")
public class FavouriteController {
    private final FavouriteService favouriteService;

    public FavouriteController(FavouriteService favouriteService) {
        this.favouriteService = favouriteService;
    }

    @GetMapping("/{favourite_id}")
    public FavouriteDTO getFavourite(@PathVariable("favourite_id") Long id) {
        // TODO: Make a check if the user who performs the request has the userId of this favourite
        return favouriteService.getFavouriteById(id);
    }

    @GetMapping("/user/{user_id}")
    public List<FavouriteDTO> getFavourites(@PathVariable("user_id") long userId) {
        // TODO: Extract the userId from the request token instead of sending it as a request param
        return favouriteService.getFavourites(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('SCOPE_api.write')")
    public FavouriteDTO createFavourite(@RequestBody @Valid CreateFavouriteDTO favourite) {
        // TODO: Extract the userId from the request token instead of sending it in the DTO
        return favouriteService.addFavourite(favourite.userId(), favourite.gameId());
    }

    @DeleteMapping("/{favourite_id}")
    @PreAuthorize("hasAuthority('SCOPE_api.write')")
    public void deleteFavourite(@PathVariable("favourite_id") Long favouriteId) {
        // TODO: Make a check if the user who performs the request has the userId of this favourite
        favouriteService.deleteFavourite(favouriteId);
    }
}
