package eu.joel_rollny.game_service.controllers.v1;

import eu.joel_rollny.game_service.dto.CreateGameDTO;
import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.dto.GameListDTO;
import eu.joel_rollny.game_service.services.GameService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@RequestMapping("/api/v1/games")
public class GameController {
    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public GameListDTO getGames(
            @RequestParam(value = "pageNumber", defaultValue = "0", required = false) int pageNumber,
            @RequestParam(value = "pageSize", defaultValue = "15", required = false) int pageSize) {
        return gameService.getGames(pageNumber, pageSize);
    }

    @PutMapping
    public GameDTO updateGame(@RequestBody @Valid GameDTO game) {
        return gameService.updateGame(game);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GameDTO createGame(@RequestBody @Valid CreateGameDTO game) {
        return gameService.createGame(game);
    }

    @GetMapping("/{game_id}")
    public GameDTO getGame(@PathVariable("game_id") Long id) {
        return gameService.getGameById(id);
    }
}