package eu.joel_rollny.review_service.controllers.v1;

import eu.joel_rollny.review_service.controllers.ReviewController;
import eu.joel_rollny.review_service.dto.CreateReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewListDTO;
import eu.joel_rollny.review_service.services.ReviewService;
import org.hamcrest.CoreMatchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@WebMvcTest(ReviewController.class)
@ExtendWith(MockitoExtension.class)
public class ReviewControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReviewService reviewService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String REVIEWS_URL = "/api/v1/reviews";
    private ReviewDTO reviewDTO;
    private final LocalDate reviewDate = LocalDate.now();

    @BeforeEach
    void createGame() {
        reviewDTO = new ReviewDTO(3L, "Mega Man rules x5", "Mega Man", 5, 67L, "Karl Kurtz", 5, reviewDate);
    }

    @Test
    public void shouldRetrieveReviewsForGameByPageNumberAndPageSize() throws Exception {
        ReviewListDTO reviewListDTO = new ReviewListDTO(1, 10, Collections.singleton(reviewDTO));
        when(reviewService.getReviewsForGame(5, 1, 10)).thenReturn(reviewListDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(REVIEWS_URL + "/game/{game_id}", 5)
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

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(REVIEWS_URL + "/user/{user_id}", 5)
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

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(REVIEWS_URL)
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

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.get(REVIEWS_URL + "/{id}", 2)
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
        CreateReviewDTO newReview = new CreateReviewDTO( "Mega Man rules x5", "Mega Man", 5, 67L, "Karl Kurtz", 5, reviewDate);
        when(reviewService.addReview(newReview)).thenReturn(reviewDTO);

        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.post(REVIEWS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(reviewDTO)));

        response.andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id", CoreMatchers.is((int) reviewDTO.id())));
        verify(reviewService, times(1)).addReview(newReview);
    }

    @Test
    public void shouldReturnUpdatedReview() throws Exception {
        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.put(REVIEWS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(reviewDTO)));

        response.andExpect(MockMvcResultMatchers.status().isOk());
        verify(reviewService, times(1)).updateReview(reviewDTO);
    }

    @Test
    public void shouldDeleteReview() throws Exception {
        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.delete(REVIEWS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .param("reviewId", reviewDTO.id() + ""));

        response.andExpect(MockMvcResultMatchers.status().isOk());
        verify(reviewService, times(1)).deleteReview(reviewDTO.id());
    }
}
