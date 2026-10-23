package eu.joel_rollny.auth_service.repositories;

import eu.joel_rollny.auth_service.domain.User;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    boolean existsByEmail(@NotBlank String email);
    boolean existsByUsername(@NotBlank String username);
}
