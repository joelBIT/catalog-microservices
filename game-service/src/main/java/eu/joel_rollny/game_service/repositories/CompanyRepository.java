package eu.joel_rollny.game_service.repositories;

import eu.joel_rollny.game_service.domain.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    Company findByName(String companyName);

    @Query(
            value = "SELECT DISTINCT c.name FROM COMPANIES c",
            nativeQuery = true
    )
    List<String> getDevelopers();

    @Query(
            value = "SELECT DISTINCT c.name FROM COMPANIES c",
            nativeQuery = true
    )
    List<String> getPublishers();
}
