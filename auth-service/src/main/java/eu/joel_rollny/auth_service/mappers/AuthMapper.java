package eu.joel_rollny.auth_service.mappers;

import eu.joel_rollny.auth_service.domain.User;
import eu.joel_rollny.auth_service.dto.UserDTO;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class AuthMapper {
    public UserDTO map(User user) {
        return new UserDTO(
                user.getId(),
                user.getEmail(),
                user.getUsername(),
                Set.copyOf(user.getRoles())
        );
    }
}
