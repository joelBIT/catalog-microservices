package eu.joel_rollny.auth_service.controllers.v1;

import eu.joel_rollny.auth_service.dto.CredentialsDTO;
import eu.joel_rollny.auth_service.dto.UserDTO;
import eu.joel_rollny.auth_service.services.AuthService;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Set;

import static eu.joel_rollny.auth_service.utils.AuthUtils.AUTH_ENDPOINT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTests {
    private static final String BASE = AUTH_ENDPOINT;

    @Mock
    private AuthService authService;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private SecurityContextRepository securityContextRepository;

    private AuthController controller;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        controller = new AuthController(authService, authenticationManager, securityContextRepository);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                // resolves @AuthenticationPrincipal Jwt from the SecurityContextHolder
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void signUp_returns201AndTheCreatedUser() throws Exception {
        UserDTO created = new UserDTO(1L, "anna@example.com", "anna@example.com", Set.of("REGULAR"));
        when(authService.signUp(new CredentialsDTO("anna@example.com", "password123"))).thenReturn(created);

        mockMvc.perform(post(BASE + "/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"anna@example.com\",\"password\":\"password123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("anna@example.com"))
                .andExpect(jsonPath("$.username").value("anna@example.com"))
                .andExpect(jsonPath("$.roles[0]").value("REGULAR"));
    }

    @Test
    void signUp_rejectsAnInvalidEmailWith400() throws Exception {
        mockMvc.perform(post(BASE + "/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\",\"password\":\"password123\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void signUp_rejectsAPasswordShorterThan8CharactersWith400() throws Exception {
        mockMvc.perform(post(BASE + "/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"anna@example.com\",\"password\":\"short\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void signUp_rejectsAPasswordLongerThan72CharactersWith400() throws Exception {
        String tooLong = "a".repeat(73); // BCrypt only looks at the first 72 bytes
        mockMvc.perform(post(BASE + "/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"anna@example.com\",\"password\":\"" + tooLong + "\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void signUp_rejectsAMissingBodyFieldWith400() throws Exception {
        mockMvc.perform(post(BASE + "/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"anna@example.com\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void signIn_withWrongCredentialsPropagatesTheErrorAndSavesNothing() {
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThatThrownBy(() -> controller.signIn(
                new CredentialsDTO("anna@example.com", "wrong-password"), request, response))
                .isInstanceOf(BadCredentialsException.class);

        verify(securityContextRepository, never()).saveContext(any(), any(), any());
    }

    @Test
    void signIn_rejectsAnInvalidPayloadWith400WithoutTryingToAuthenticate() throws Exception {
        mockMvc.perform(post(BASE + "/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\",\"password\":\"password123\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authenticationManager, securityContextRepository);
    }

    @Test
    void changePassword_returns204AndPassesTheUserIdFromTheTokenSubject() throws Exception {
        authenticateWithSubject("42");

        mockMvc.perform(put(BASE + "/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newPassword\":\"new-password-1\",\"currentPassword\":\"old-password\"}"))
                .andExpect(status().isNoContent());

        verify(authService).changePassword("old-password", "new-password-1", 42L);
    }

    @Test
    void changePassword_rejectsATokenWithoutANumericSubject() {
        authenticateWithSubject("internal-service"); // a client-credentials token: the subject is a client id

        assertThatThrownBy(() -> mockMvc.perform(put(BASE + "/password")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"newPassword\":\"new-password-1\",\"currentPassword\":\"old-password\"}")))
                .isInstanceOf(ServletException.class)
                .hasCauseInstanceOf(AccessDeniedException.class);

        verifyNoInteractions(authService);
    }

    @Test
    void changePassword_rejectsAShortNewPasswordWith400() throws Exception {
        authenticateWithSubject("42");

        mockMvc.perform(put(BASE + "/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newPassword\":\"short\",\"currentPassword\":\"old-password\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void changeEmail_returns204AndPassesTheUserIdFromTheTokenSubject() throws Exception {
        authenticateWithSubject("42");

        mockMvc.perform(put(BASE + "/email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"new@example.com\",\"currentPassword\":\"current-password\"}"))
                .andExpect(status().isNoContent());

        verify(authService).changeEmail("new@example.com", "current-password", 42L);
    }

    @Test
    void changeEmail_rejectsAnInvalidEmailWith400() throws Exception {
        authenticateWithSubject("42");

        mockMvc.perform(put(BASE + "/email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nope\",\"currentPassword\":\"current-password\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void changeEmail_rejectsATokenWithoutANumericSubject() {
        authenticateWithSubject("internal-service");

        assertThatThrownBy(() -> mockMvc.perform(put(BASE + "/email")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"new@example.com\",\"currentPassword\":\"current-password\"}")))
                .isInstanceOf(ServletException.class)
                .hasCauseInstanceOf(AccessDeniedException.class);

        verifyNoInteractions(authService);
    }

    @Test
    void changeUsername_returns204AndPassesTheUserIdFromTheTokenSubject() throws Exception {
        authenticateWithSubject("42");

        mockMvc.perform(put(BASE + "/username")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"new.name_1\"}"))
                .andExpect(status().isNoContent());

        verify(authService).changeUsername("new.name_1", 42L);
    }

    @Test
    void changeUsername_rejectsInvalidUsernamesWith400() throws Exception {
        authenticateWithSubject("42");

        for (String invalid : new String[]{"ab", "bad name!", "x".repeat(51), "has@symbol"}) {
            mockMvc.perform(put(BASE + "/username")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"" + invalid + "\"}"))
                    .andExpect(status().isBadRequest());
        }

        verifyNoInteractions(authService);
    }

    @Test
    void changeUsername_rejectsATokenWithoutANumericSubject() {
        authenticateWithSubject("internal-service");

        assertThatThrownBy(() -> mockMvc.perform(put(BASE + "/username")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"newname\"}")))
                .isInstanceOf(ServletException.class)
                .hasCauseInstanceOf(AccessDeniedException.class);

        verifyNoInteractions(authService);
    }

    /**
     * Standalone MockMvc does not run method security, so this only guards against the annotation being
     * removed or weakened by accident. To test that a token WITHOUT api.write really gets 403, use a
     * security-enabled test (@WebMvcTest or @SpringBootTest with jwt() from spring-security-test).
     */
    @Test
    void theEndpointsThatChangeAccountDataRequireTheApiWriteScope() {
        for (String name : new String[]{"changePassword", "changeEmail", "changeUsername"}) {
            Method method = Arrays.stream(AuthController.class.getDeclaredMethods())
                    .filter(m -> m.getName().equals(name))
                    .findFirst()
                    .orElseThrow();

            PreAuthorize annotation = method.getAnnotation(PreAuthorize.class);

            assertThat(annotation).as("@PreAuthorize on %s", name).isNotNull();
            assertThat(annotation.value()).isEqualTo("hasAuthority('SCOPE_api.write')");
        }
    }

    /**
     * Puts a JWT with the given subject into the security context, like the resource server filter would.
     */
    private static void authenticateWithSubject(String subject) {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .subject(subject)
                .claim("scope", "api.write")
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
    }
}
