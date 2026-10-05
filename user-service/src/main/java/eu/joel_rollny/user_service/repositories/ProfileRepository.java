package eu.joel_rollny.user_service.repositories;

import eu.joel_rollny.user_service.domain.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
}
