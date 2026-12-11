package eu.joel_rollny.auth_service.security;

import eu.joel_rollny.auth_service.domain.User;
import eu.joel_rollny.auth_service.domain.UserRole;
import eu.joel_rollny.auth_service.repositories.AuthRepository;
import eu.joel_rollny.auth_service.services.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full-stack check of the session invalidation: sign in, change something about the user, then ask
 * /oauth2/authorize with the old session cookie.
 *
 * The properties replace what the config server normally provides. Users are created through the repository and
 * only password change and enable/disable are used, because those do not write outbox events, so no Kafka broker
 * is needed.
 */
@SpringBootTest(properties = {
        "spring.cloud.config.enabled=false",
        "spring.config.import=",
        "spring.datasource.url=jdbc:h2:mem:sessiontest;DB_CLOSE_DELAY=-1",
        "spring.datasource.driverClassName=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=sa",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.defer-datasource-initialization=true",
        "spring.jpa.open-in-view=false",
        "spring.sql.init.mode=always",
        "spring.sql.init.schema-locations=classpath:org/springframework/security/oauth2/server/authorization/oauth2-authorization-schema.sql",
        "spring.kafka.bootstrap-servers=localhost:1",
        "spring.kafka.admin.auto-create=false",
        "events.user-topic=user-events",
        "auth.issuer=http://localhost:8080",
        "auth.clients.web-redirect-uri=http://127.0.0.1:3000/callback",
        "auth.clients.service-secret=test-service-secret",
        "auth.clients.gateway-secret=test-gateway-secret",
        "gateway.internal-issuer=https://gateway.internal",
        "gateway.internal-jwks-uri=http://localhost:1/.well-known/internal-jwks.json"
})
@AutoConfigureMockMvc
class SessionInvalidationIntegrationTests {
    private static final String PASSWORD = "correct-horse-1";
    private static final String REDIRECT_URI = "http://127.0.0.1:3000/callback";
    private static final String CODE_CHALLENGE = "E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private AuthRepository authRepository;
    @Autowired
    private AuthService authService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private User createUser() {
        User user = new User();
        user.setEmail("user-" + UUID.randomUUID() + "@example.com");
        user.setUsername("u" + UUID.randomUUID().toString().replace("-", "").substring(0, 10));
        user.setPasswordHash(passwordEncoder.encode(PASSWORD));
        user.setRoles(UserRole.REGULAR.label);
        user.setEnabled(true);
        return authRepository.saveAndFlush(user);
    }

    private MockHttpSession signIn(String email, String password) throws Exception {
        String body = """
                {"email":"%s","password":"%s"}""".formatted(email, password);
        MvcResult result = mockMvc.perform(post("/api/v1/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session, "signin should create a session");
        return session;
    }

    /**
     * Asks for an authorization code the way a browser would, so a missing login redirects instead of returning 401.
     *
     * The parameters must be in the real query string (queryParam, not param): Spring Authorization Server reads GET
     * parameters from request.getQueryString(), so parameters added with param() are ignored and the request is
     * rejected with 400 invalid_request.
     */
    private ResultActions authorize(MockHttpSession session) throws Exception {
        return mockMvc.perform(get("/oauth2/authorize")
                .session(session)
                .accept(MediaType.TEXT_HTML)
                .queryParam("response_type", "code")
                .queryParam("client_id", "web-app")
                .queryParam("scope", "openid")
                .queryParam("redirect_uri", REDIRECT_URI)
                .queryParam("state", "abc")
                .queryParam("code_challenge", CODE_CHALLENGE)
                .queryParam("code_challenge_method", "S256"));
    }

    private void assertIssuesCode(ResultActions result) throws Exception {
        result.andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", startsWith(REDIRECT_URI + "?code=")));
    }

    private void assertSentToLogin(ResultActions result) throws Exception {
        result.andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(header().string("Location", not(containsString("code="))));
    }

    @Test
    void freshSessionCanGetAnAuthorizationCode() throws Exception {
        User user = createUser();
        MockHttpSession session = signIn(user.getEmail(), PASSWORD);

        assertIssuesCode(authorize(session));
    }

    @Test
    void passwordChangeEndsTheOldSession() throws Exception {
        User user = createUser();
        MockHttpSession oldSession = signIn(user.getEmail(), PASSWORD);
        assertIssuesCode(authorize(oldSession));

        authService.changePassword(PASSWORD, "another-password-2", user.getId());

        assertSentToLogin(authorize(oldSession));
    }

    @Test
    void signingInAgainAfterAPasswordChangeWorks() throws Exception {
        User user = createUser();
        MockHttpSession oldSession = signIn(user.getEmail(), PASSWORD);

        authService.changePassword(PASSWORD, "another-password-2", user.getId());
        MockHttpSession newSession = signIn(user.getEmail(), "another-password-2");

        assertSentToLogin(authorize(oldSession));
        assertIssuesCode(authorize(newSession));
    }

    @Test
    void disablingTheUserEndsTheSession() throws Exception {
        User user = createUser();
        MockHttpSession session = signIn(user.getEmail(), PASSWORD);
        assertIssuesCode(authorize(session));

        authService.setEnabled(user.getId(), false);

        assertSentToLogin(authorize(session));
    }

    @Test
    void anotherUsersSessionIsNotAffected() throws Exception {
        User alice = createUser();
        User bob = createUser();
        MockHttpSession aliceSession = signIn(alice.getEmail(), PASSWORD);
        MockHttpSession bobSession = signIn(bob.getEmail(), PASSWORD);

        authService.changePassword(PASSWORD, "another-password-2", alice.getId());

        assertSentToLogin(authorize(aliceSession));
        assertIssuesCode(authorize(bobSession));
    }
}
