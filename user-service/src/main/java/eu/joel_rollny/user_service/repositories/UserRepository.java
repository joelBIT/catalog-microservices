package eu.joel_rollny.user_service.repositories;

import eu.joel_rollny.user_service.domain.User;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @Override
    @EntityGraph(attributePaths = {"address", "profile"})
    Optional<User> findById(@NonNull Long id);

    Optional<User> findByUserId(long userId);

    @EntityGraph(attributePaths = {"address", "profile"})
    Optional<User> findDetailedByUserId(long userId);

    @Override
    @EntityGraph(attributePaths = {"address", "profile"})
    Page<User> findAll(@NonNull Pageable pageable);

    boolean existsByUserId(long userId);
}
