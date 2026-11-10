package eu.joel_rollny.game_service.repositories;

import eu.joel_rollny.game_service.domain.Favourite;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavouriteRepository extends JpaRepository<Favourite, Long> {
    @EntityGraph(attributePaths = "game")
    List<Favourite> findByUserId(Long userId);

    @Override
    @EntityGraph(attributePaths = "game")
    Optional<Favourite> findById(Long id);

    void deleteById(long favouriteId);
}
