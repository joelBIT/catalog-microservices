package eu.joel_rollny.game_service.controllers.v1;

import eu.joel_rollny.game_service.dto.CreateFavouriteDTO;
import eu.joel_rollny.game_service.dto.FavouriteDTO;
import eu.joel_rollny.game_service.services.FavouriteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static eu.joel_rollny.game_service.utils.GameUtils.FAVOURITES_ENDPOINT;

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
    public FavouriteDTO getFavourite(@PathVariable("favourite_id") Long id) {
        return favouriteService.getFavouriteById(id);
    }

    @GetMapping("/user/{user_id}")
    public List<FavouriteDTO> getFavourites(@PathVariable("user_id") long userId) {
        return favouriteService.getFavourites(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('SCOPE_api.write')")
    public FavouriteDTO createFavourite(@RequestBody @Valid CreateFavouriteDTO favourite, @AuthenticationPrincipal Jwt jwt) {
        return favouriteService.addFavourite(favourite.userId(), favourite.gameId(), userId(jwt));
    }

    @DeleteMapping("/{favourite_id}")
    @PreAuthorize("hasAuthority('SCOPE_api.write')")
    public void deleteFavourite(@PathVariable("favourite_id") Long favouriteId, @AuthenticationPrincipal Jwt jwt) {
        favouriteService.deleteFavourite(favouriteId, userId(jwt));
    }

    /**
     * The "sub" claim of the internal JWT is the user ID. A token without a numeric subject (for example a
     * client-credentials token, whose subject is a client id) does not belong to a user and is refused.
     */
    private static long userId(Jwt jwt) {
        try {
            return Long.parseLong(jwt.getSubject());
        } catch (NumberFormatException e) {
            throw new AccessDeniedException("Token does not belong to a user");
        }
    }
}
