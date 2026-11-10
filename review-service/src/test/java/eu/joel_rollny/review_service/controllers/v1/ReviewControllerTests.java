package eu.joel_rollny.review_service.controllers.v1;

import eu.joel_rollny.review_service.dto.CreateReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewListDTO;
import eu.joel_rollny.review_service.dto.UpdateReviewDTO;
import eu.joel_rollny.review_service.services.ReviewService;
import org.hamcrest.CoreMatchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.Collections;

import static eu.joel_rollny.review_service.utils.ReviewUtils.REVIEWS_ENDPOINT;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class ReviewControllerTests {

    @Mock
    private ReviewService reviewService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private ReviewDTO reviewDTO;
    private UpdateReviewDTO updateReviewDTO;
    private final LocalDate reviewDate = LocalDate.now();
    private MockMvc mockMvc;

    @BeforeEach
    void createGame() {
        reviewDTO = new ReviewDTO(3L, "Mega Man rules x5", "Mega Man", 5, 67L, "Karl Kurtz", 5, reviewDate);
        updateReviewDTO = new UpdateReviewDTO(3L, "Mega Man rules x5", "Mega Man", "Karl Kurtz", 5);
        mockMvc = MockMvcBuilders.standaloneSetup(new ReviewController(reviewService))
                // resolves @AuthenticationPrincipal Jwt from the SecurityContextHolder
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @Test
    public void shouldRetrieveReviewsForGameByPageNumberAndPageSize() throws Exception {
        ReviewListDTO reviewListDTO = new ReviewListDTO(1, 10, Collections.singleton(reviewDTO));
        when(reviewService.getReviewsForGame(5, 1, 10)).thenReturn(reviewListDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(REVIEWS_ENDPOINT + "/game/{game_id}", 5)
                .contentType(MediaType.APPLICATION_JSON)
                .param("pageNumber", "1")
                .param("pageSize", "10"));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.reviews.size()", CoreMatchers
                        .is(reviewListDTO.reviews().size())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.pageSize", CoreMatchers.is(10)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.pageNumber", CoreMatchers.is(1)));
    }

    @Test
    public void shouldRetrieveReviewsForReviewerByPageNumberAndPageSize() throws Exception {
        ReviewListDTO reviewListDTO = new ReviewListDTO(1, 10, Collections.singleton(reviewDTO));
        when(reviewService.getReviewsForUser(5, 1, 10)).thenReturn(reviewListDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(REVIEWS_ENDPOINT + "/user/{user_id}", 5)
                .contentType(MediaType.APPLICATION_JSON)
                .param("pageNumber", "1")
                .param("pageSize", "10"));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.reviews.size()", CoreMatchers
                        .is(reviewListDTO.reviews().size())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.pageSize", CoreMatchers.is(10)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.pageNumber", CoreMatchers.is(1)));
    }

    @Test
    public void shouldRetrieveReviewsByPageNumberAndPageSize() throws Exception {
        ReviewListDTO reviewListDTO = new ReviewListDTO(1, 10, Collections.singleton(reviewDTO));
        when(reviewService.getAllReviews(1, 10)).thenReturn(reviewListDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(REVIEWS_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .param("pageNumber", "1")
                .param("pageSize", "10"));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.reviews.size()", CoreMatchers
                        .is(reviewListDTO.reviews().size())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.pageSize", CoreMatchers.is(10)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.pageNumber", CoreMatchers.is(1)));
    }

    @Test
    public void shouldReturnReviewById() throws Exception {
        when(reviewService.getReviewById(2)).thenReturn(reviewDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(REVIEWS_ENDPOINT + "/{id}", 2)
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.gameId", CoreMatchers.is(reviewDTO.gameId())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.heading", CoreMatchers.is(reviewDTO.heading())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.reviewerId", CoreMatchers.is((int) reviewDTO.reviewerId())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.reviewerName", CoreMatchers.is(reviewDTO.reviewerName())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.review", CoreMatchers.is(reviewDTO.review())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.rating", CoreMatchers.is(reviewDTO.rating())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.date", CoreMatchers.is(reviewDTO.date().toString())));
    }

    @Test
    public void shouldReturnCreatedReview() throws Exception {
        authenticateWithSubject(reviewDTO.reviewerId() + "");
        CreateReviewDTO newReview = new CreateReviewDTO( "Mega Man rules x5", "Mega Man", 5,  "Karl Kurtz", 5);
        when(reviewService.addReview(newReview, reviewDTO.reviewerId())).thenReturn(reviewDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.post(REVIEWS_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(reviewDTO)));

        response.andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id", CoreMatchers.is((int) reviewDTO.id())));
        verify(reviewService, times(1)).addReview(newReview, reviewDTO.reviewerId());
    }

    @Test
    public void shouldReturnUpdatedReview() throws Exception {
        authenticateWithSubject(reviewDTO.reviewerId() + "");
        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.put(REVIEWS_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(reviewDTO)));

        response.andExpect(MockMvcResultMatchers.status().isOk());
        verify(reviewService, times(1)).updateReview(updateReviewDTO, reviewDTO.reviewerId());
    }

    @Test
    public void shouldDeleteReview() throws Exception {
        authenticateWithSubject(reviewDTO.reviewerId() + "");
        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.delete(REVIEWS_ENDPOINT + "/{review_id}", reviewDTO.id())
                .contentType(MediaType.APPLICATION_JSON));

        response.andExpect(MockMvcResultMatchers.status().isOk());
        verify(reviewService, times(1)).deleteReview(reviewDTO.id(), reviewDTO.reviewerId());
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
