package eu.joel_rollny.auth_service.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.stereotype.Component;

@Component
public class UserTokenRevoker {
    private static final Logger logger = LoggerFactory.getLogger(UserTokenRevoker.class);
    private final JdbcOperations jdbc;

    public UserTokenRevoker(JdbcOperations jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Deletes every access/refresh token issued to this user. Introspection then returns active=false.
     */
    public void revokeAllFor(String principalName) {
        int removed = jdbc.update("DELETE FROM oauth2_authorization WHERE principal_name = ?", principalName);
        logger.info("Revoked {} authorization(s) for principal {}", removed, principalName);
    }
}