package eu.joel_rollny.auth_service.repositories;

import eu.joel_rollny.auth_service.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AuthRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);

    @Query("select u.securityVersion from User u where u.id = :id")
    Optional<Long> findSecurityVersion(@Param("id") long id);

    /** Empty when the user is missing or disabled. */
    @Query("select u.securityVersion from User u where u.id = :id and u.enabled = true")
    Optional<Long> findActiveSecurityVersion(@Param("id") long id);
}
