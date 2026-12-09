package eu.joel_rollny.game_service.controllers.v1;

import eu.joel_rollny.game_service.dto.CreateGameDTO;
import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.dto.GameListDTO;
import eu.joel_rollny.game_service.services.GameService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static eu.joel_rollny.game_service.utils.GameUtils.GAMES_ENDPOINT;

@RestController
@Validated
@RequestMapping(GAMES_ENDPOINT)
public class GameController {
    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public GameListDTO getGames(
            @RequestParam(value = "pageNumber", defaultValue = "0") @Min(0) int pageNumber,
            @RequestParam(value = "pageSize", defaultValue = "15") @Min(1) @Max(100) int pageSize) {
        return gameService.getGames(pageNumber, pageSize);
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('SCOPE_api.write')")
    public GameDTO updateGame(@RequestBody @Valid GameDTO game) {
        return gameService.updateGame(game);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('SCOPE_api.write')")
    public GameDTO createGame(@RequestBody @Valid CreateGameDTO game) {
        return gameService.createGame(game);
    }

    @GetMapping("/{game_id}")
    public GameDTO getGame(@PathVariable("game_id") Long id) {
        return gameService.getGameById(id);
    }
}