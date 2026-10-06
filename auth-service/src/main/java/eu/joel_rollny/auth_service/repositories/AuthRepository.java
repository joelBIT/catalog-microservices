package eu.joel_rollny.auth_service.repositories;

import eu.joel_rollny.auth_service.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
}
