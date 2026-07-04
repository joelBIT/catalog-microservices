package eu.joel_rollny.game_service.repositories;

import eu.joel_rollny.game_service.domain.Game;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameRepository extends JpaRepository<Game, Long>  {
    List<Game> findByDeveloperName(String developerName);
    List<Game> findByPublisherName(String publisherName);
}