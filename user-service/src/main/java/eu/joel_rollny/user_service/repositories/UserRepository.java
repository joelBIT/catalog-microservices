package eu.joel_rollny.user_service.repositories;

import eu.joel_rollny.user_service.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
