package eu.joel_rollny.auth_service.controllers.v1;

import eu.joel_rollny.auth_service.exceptions.DuplicateException;
import eu.joel_rollny.auth_service.exceptions.NotFoundException;
import eu.joel_rollny.auth_service.services.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.stream.Stream;

import static eu.joel_rollny.auth_service.utils.AuthUtils.AUTH_ENDPOINT;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests for PUT /password, /email and /username.
 * Runs the real security configuration (both filter chains) with a mocked AuthService, so 401/403
 * behavior is the real behavior, while the business logic is out of scope here.
 *
 * The update endpoints receive the short-lived JWT minted by the gateway, so the tests use the
 * jwt() post-processor to stand in for it. Its "scope" claim becomes SCOPE_... authorities.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        // Don't try to reach a config server during tests.
        "spring.cloud.config.enabled=false",
        // Values normally supplied by the config server. Any syntactically valid value works:
        // nothing is fetched from these URLs in these tests.
        "auth.issuer=http://localhost:9000",
        "auth.clients.web-redirect-uri=http://localhost:3000/callback",
        "auth.clients.service-secret=test-service-secret",
        "auth.clients.gateway-secret=test-gateway-secret",
        "gateway.internal-jwks-uri=http://localhost:8080/internal/jwks.json",
        "gateway.internal-issuer=http://localhost:8080"
})
public class AuthControllerTests {
    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    AuthService authService;

    private static final String SUBJECT = "alice@example.com";
    private static final String PASSWORD_BODY = "{\"currentPassword\":\"OldPassw0rd!\",\"newPassword\":\"NewPassw0rd!\"}";
    private static final String EMAIL_BODY = "{\"email\":\"new@example.com\",\"currentPassword\":\"OldPassw0rd!\"}";
    private static final String USERNAME_BODY = "{\"username\":\"new.name\"}";

    /**
     * A JWT as the gateway would forward it: subject = the user's email, scope = what the client was granted.
     */
    private static RequestPostProcessor tokenWithScope(String scope) {
        return jwt().jwt(j -> j.subject(SUBJECT).claim("scope", scope));
    }

    @Test
    void changePassword_returns204_andPassesPasswordsAndSubjectToService() throws Exception {
        mockMvc.perform(put(AUTH_ENDPOINT + "/password")
                        .with(tokenWithScope("api.write"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PASSWORD_BODY))
                .andExpect(status().isNoContent());

        verify(authService).changePassword("OldPassw0rd!", "NewPassw0rd!", SUBJECT);
    }

    @Test
    void changeEmail_returns204_andPassesEmailPasswordAndSubjectToService() throws Exception {
        mockMvc.perform(put(AUTH_ENDPOINT + "/email")
                        .with(tokenWithScope("api.write"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMAIL_BODY))
                .andExpect(status().isNoContent());

        verify(authService).changeEmail("new@example.com", "OldPassw0rd!", SUBJECT);
    }

    @Test
    void changeUsername_returns204_andPassesUsernameAndSubjectToService() throws Exception {
        mockMvc.perform(put(AUTH_ENDPOINT + "/username")
                        .with(tokenWithScope("api.write"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(USERNAME_BODY))
                .andExpect(status().isNoContent());

        verify(authService).changeUsername("new.name", SUBJECT);
    }

    @Test
    void tokenWithSeveralScopes_stillWorksWhenApiWriteIsAmongThem() throws Exception {
        mockMvc.perform(put(AUTH_ENDPOINT + "/username")
                        .with(tokenWithScope("openid api.read api.write"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(USERNAME_BODY))
                .andExpect(status().isNoContent());
    }

    static Stream<Arguments> invalidBodies() {
        return Stream.of(
                // password: too short, blank current password
                arguments("/password", """
                        {"currentPassword":"OldPassw0rd!","newPassword":"short"}
                        """),
                arguments("/password", """
                        {"currentPassword":"","newPassword":"NewPassw0rd!"}
                        """),
                // email: not an email, missing current password
                arguments("/email", """
                        {"email":"not-an-email","currentPassword":"OldPassw0rd!"}
                        """),
                arguments("/email", """
                        {"email":"new@example.com"}
                        """),
                // username: too short, illegal characters, too long
                arguments("/username", """
                        {"username":"ab"}
                        """),
                arguments("/username", """
                        {"username":"bad name!"}
                        """),
                arguments("/username", """
                        {"username":"%s"}
                        """.formatted("a".repeat(51)))
        );
    }

    @ParameterizedTest(name = "PUT {0} with invalid body -> 400")
    @MethodSource("invalidBodies")
    void invalidBody_returns400_andNeverReachesService(String path, String body) throws Exception {
        mockMvc.perform(put(AUTH_ENDPOINT + path)
                        .with(tokenWithScope("api.write"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void changeEmail_returns409_whenEmailIsAlreadyTaken() throws Exception {
        doThrow(new DuplicateException("Email already in use"))
                .when(authService).changeEmail(anyString(), anyString(), anyString());

        mockMvc.perform(put(AUTH_ENDPOINT + "/email")
                        .with(tokenWithScope("api.write"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMAIL_BODY))
                .andExpect(status().isConflict());
    }

    @Test
    void changeUsername_returns409_whenUsernameIsAlreadyTaken() throws Exception {
        doThrow(new DuplicateException("Username already in use"))
                .when(authService).changeUsername(anyString(), anyString());

        mockMvc.perform(put(AUTH_ENDPOINT + "/username")
                        .with(tokenWithScope("api.write"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(USERNAME_BODY))
                .andExpect(status().isConflict());
    }

    /**
     * The service throws BadCredentialsException when the current password is wrong, and the
     * GlobalExceptionHandler maps every AuthenticationException to 401 "Invalid credentials".
     */
    @Test
    void changePassword_returns401_whenCurrentPasswordIsWrong() throws Exception {
        doThrow(new BadCredentialsException("Invalid credentials"))
                .when(authService).changePassword(anyString(), anyString(), anyString());

        mockMvc.perform(put(AUTH_ENDPOINT + "/password")
                        .with(tokenWithScope("api.write"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PASSWORD_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changeEmail_returns401_whenCurrentPasswordIsWrong() throws Exception {
        doThrow(new BadCredentialsException("Invalid credentials"))
                .when(authService).changeEmail(anyString(), anyString(), anyString());

        mockMvc.perform(put(AUTH_ENDPOINT + "/email")
                        .with(tokenWithScope("api.write"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMAIL_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changeUsername_returns404_whenUserNoLongerExists() throws Exception {
        doThrow(new NotFoundException("User not found"))
                .when(authService).changeUsername(anyString(), anyString());

        mockMvc.perform(put(AUTH_ENDPOINT + "/username")
                        .with(tokenWithScope("api.write"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(USERNAME_BODY))
                .andExpect(status().isNotFound());
    }

    static Stream<Arguments> endpoints() {
        return Stream.of(
                arguments("/password", PASSWORD_BODY),
                arguments("/email", EMAIL_BODY),
                arguments("/username", USERNAME_BODY)
        );
    }

    /**
     * Valid token, but the client was only granted api.read. @PreAuthorize rejects it.
     */
    @ParameterizedTest(name = "PUT {0} with api.read only -> 403")
    @MethodSource("endpoints")
    void validTokenWithoutApiWriteScope_returns403(String path, String body) throws Exception {
        mockMvc.perform(put(AUTH_ENDPOINT + path)
                        .with(tokenWithScope("api.read"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());

        verifyNoInteractions(authService);
    }

    /**
     * Token carries no scope at all.
     */
    @ParameterizedTest(name = "PUT {0} with empty scope -> 403")
    @MethodSource("endpoints")
    void validTokenWithEmptyScope_returns403(String path, String body) throws Exception {
        mockMvc.perform(put(AUTH_ENDPOINT + path)
                        .with(tokenWithScope(""))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());

        verifyNoInteractions(authService);
    }

    /**
     * A bearer token that is not a valid JWT. The resource-server filter rejects it before any controller
     * code runs. This is the realistic 401: it carries an Authorization header, so CSRF is skipped too.
     */
    @ParameterizedTest(name = "PUT {0} with a malformed bearer token -> 401")
    @MethodSource("endpoints")
    void malformedBearerToken_returns401(String path, String body) throws Exception {
        mockMvc.perform(put(AUTH_ENDPOINT + path)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer this-is-not-a-jwt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(header().exists(HttpHeaders.WWW_AUTHENTICATE));

        verifyNoInteractions(authService);
    }

    /**
     * No Authorization header at all. The request is rejected and never reaches the service, but with
     * the current config this is most likely a 403 from the CSRF filter, not a 401 (see the note in the
     * accompanying message), so the test only asserts "rejected with a 4xx".
     */
    @ParameterizedTest(name = "PUT {0} without any token -> rejected")
    @MethodSource("endpoints")
    void missingToken_isRejected_andNeverReachesService(String path, String body) throws Exception {
        mockMvc.perform(put(AUTH_ENDPOINT + path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().is4xxClientError());

        verifyNoInteractions(authService);
    }
}
