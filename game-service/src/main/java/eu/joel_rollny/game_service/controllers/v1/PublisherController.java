package eu.joel_rollny.game_service.controllers.v1;

import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.services.PublisherService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static eu.joel_rollny.game_service.utils.GameUtils.PUBLISHERS_ENDPOINT;

@RestController
@RequestMapping(PUBLISHERS_ENDPOINT)
public class PublisherController {
    private final PublisherService publisherService;

    public PublisherController(PublisherService publisherService) {
        this.publisherService = publisherService;
    }

    @GetMapping
    public List<String> getPublishers() {
        return publisherService.getPublishers();
    }

    @GetMapping("/{publisher_name}/games")
    public List<GameDTO> getGamesByPublisher(@PathVariable("publisher_name") String publisherName) {
        return publisherService.getGamesByPublisher(publisherName);
    }
}