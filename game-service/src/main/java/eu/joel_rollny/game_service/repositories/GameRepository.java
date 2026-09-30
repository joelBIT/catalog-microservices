package eu.joel_rollny.game_service.repositories;

import eu.joel_rollny.game_service.domain.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Case is ignored because it does not really matter since it is the same category or company even if the case
 * differs.
 */
public interface GameRepository extends JpaRepository<Game, Long>  {
    List<Game> findByDeveloperIgnoreCase(String developerName);
    List<Game> findByPublisherIgnoreCase(String publisherName);
    List<Game> findByCategoryIgnoreCase(String category);

    @Query(
            value = "SELECT DISTINCT g.developer FROM GAMES g",
            nativeQuery = true
    )
    List<String> getDevelopers();

    @Query(
            value = "SELECT DISTINCT g.publisher FROM GAMES g",
            nativeQuery = true
    )
    List<String> getPublishers();

    @Query(
            value = "SELECT DISTINCT g.category FROM GAMES g",
            nativeQuery = true
    )
    List<String> getCategories();
}