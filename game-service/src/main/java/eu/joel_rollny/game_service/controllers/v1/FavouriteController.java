package eu.joel_rollny.game_service.controllers.v1;

import eu.joel_rollny.game_service.dto.CreateFavouriteDTO;
import eu.joel_rollny.game_service.dto.FavouriteDTO;
import eu.joel_rollny.game_service.services.FavouriteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static eu.joel_rollny.game_service.utils.GameUtils.*;

/**
 * Handles collections of games (i.e., games a user has marked as "favourite").
 */
@RestController
@Validated
@RequestMapping(FAVOURITES_ENDPOINT)
public class FavouriteController {
    private final FavouriteService favouriteService;

    public FavouriteController(FavouriteService favouriteService) {
        this.favouriteService = favouriteService;
    }

    @GetMapping("/{favourite_id}")
    @PreAuthorize("hasAuthority('SCOPE_api.read')")
    public FavouriteDTO getFavourite(@PathVariable("favourite_id") Long id, @AuthenticationPrincipal Jwt jwt) {
        return favouriteService.getFavouriteById(id, userId(jwt), isAdmin());
    }

    @GetMapping("/user/{user_id}")
    @PreAuthorize("hasAuthority('SCOPE_api.read')")
    public List<FavouriteDTO> getFavourites(@PathVariable("user_id") long userId, @AuthenticationPrincipal Jwt jwt) {
        return favouriteService.getFavourites(userId, userId(jwt), isAdmin());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('SCOPE_api.write')")
    public FavouriteDTO createFavourite(@RequestBody @Valid CreateFavouriteDTO favourite, @AuthenticationPrincipal Jwt jwt) {
        return favouriteService.addFavourite(favourite.userId(), favourite.gameId(), userId(jwt));
    }

    @DeleteMapping("/{favourite_id}")
    @PreAuthorize("hasAuthority('SCOPE_api.write')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFavourite(@PathVariable("favourite_id") Long favouriteId, @AuthenticationPrincipal Jwt jwt) {
        favouriteService.deleteFavourite(favouriteId, userId(jwt));
    }
}
