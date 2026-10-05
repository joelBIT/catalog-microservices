package eu.joel_rollny.user_service.repositories;

import eu.joel_rollny.user_service.domain.Address;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressRepository extends JpaRepository<Address, Long> {
}
