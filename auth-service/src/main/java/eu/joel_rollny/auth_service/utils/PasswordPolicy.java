package eu.joel_rollny.auth_service.utils;

import eu.joel_rollny.auth_service.exceptions.BadRequestException;

import java.nio.charset.StandardCharsets;

/**
 * bcrypt reads at most 72 bytes of a password, so a longer one is either silently truncated or rejected by the
 * encoder, depending on the Spring Security version. Refuse it up front instead. The limit is in UTF-8 bytes, not
 * characters, so a password with non-ASCII characters hits it sooner.
 */
public final class PasswordPolicy {
    public static final int MAX_BYTES = 72;

    private PasswordPolicy() {}

    public static void requireBcryptCompatible(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw new BadRequestException(
                    "Password is too long: at most " + MAX_BYTES + " bytes (characters outside A-Z, a-z and 0-9 can use several bytes)");
        }
    }
}