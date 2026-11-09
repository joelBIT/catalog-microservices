package eu.joel_rollny.game_service.controllers.v1;

import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.services.DeveloperService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static eu.joel_rollny.game_service.utils.GameUtils.DEVELOPERS_ENDPOINT;

@RestController
@RequestMapping(DEVELOPERS_ENDPOINT)
public class DeveloperController {
    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @GetMapping
    public List<String> getDevelopers() {
        return developerService.getDevelopers();
    }

    @GetMapping("/{developer_name}/games")
    public List<GameDTO> getGamesByDeveloper(@PathVariable("developer_name") String developerName) {
        return developerService.getGamesByDeveloper(developerName);
    }
}