package eu.joel_rollny.auth_service.mappers;

import eu.joel_rollny.auth_service.domain.User;
import eu.joel_rollny.auth_service.dto.UserDTO;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {
    public UserDTO map(User user) {
        return new UserDTO(
                user.getId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getUsername(),
                user.getRole()
        );
    }
}
