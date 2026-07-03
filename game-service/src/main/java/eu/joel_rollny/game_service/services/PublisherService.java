package eu.joel_rollny.game_service.services;

import eu.joel_rollny.game_service.dto.GameDTO;

import java.util.List;

public interface PublisherService {
    List<String> getPublishers();
    List<GameDTO> getGamesByPublisher(String publisherName);
}
