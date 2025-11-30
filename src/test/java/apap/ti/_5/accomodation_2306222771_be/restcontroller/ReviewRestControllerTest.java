package apap.ti._5.accomodation_2306222771_be.restcontroller;

import apap.ti._5.accomodation_2306222771_be.restdto.request.review.CreateReviewRequestDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.response.review.ReviewResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restservice.ReviewRestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("ReviewRestController Unit Tests")
class ReviewRestControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private ReviewRestService reviewRestService;

    @InjectMocks
    private ReviewRestController reviewRestController;

    private UUID customerId;
    private UUID reviewId;
    private String propertyId;
    private String bookingId;
    private ReviewResponseDTO sampleReview;
    private CreateReviewRequestDTO createReviewRequest;

    @BeforeEach
    void setUp() {
        // Initialize mocks
        MockitoAnnotations.openMocks(this);
        
        // Setup MockMvc
        mockMvc = MockMvcBuilders.standaloneSetup(reviewRestController).build();
        objectMapper = new ObjectMapper();

        // Setup test data
        customerId = UUID.randomUUID();
        reviewId = UUID.randomUUID();
        propertyId = "PROP-001";
        bookingId = "BOOKING-001";

        sampleReview = ReviewResponseDTO.builder()
                .reviewId(reviewId.toString())
                .accommodationId(bookingId)
                .overallRating(4.5)
                .cleanliness(5)
                .facility(4)
                .service(4)
                .value(5)
                .comment("Excellent accommodation!")
                .createdDate(LocalDateTime.now())
                .customerId(customerId.toString())
                .propertyId(propertyId)
                .build();

        createReviewRequest = CreateReviewRequestDTO.builder()
                .bookingId(bookingId)
                .cleanlinessRating(5)
                .facilityRating(4)
                .serviceRating(4)
                .valueRating(5)
                .comment("Great place to stay!")
                .build();
    }

    // ✅ GET ALL REVIEWS - BERHASIL
    @Test
    @DisplayName("✅ Get All Reviews By Property ID - Success")
    void testGetAllReviewsByPropertyId_Success() throws Exception {
        List<ReviewResponseDTO> reviews = List.of(sampleReview);
        when(reviewRestService.getAllReviewsByPropertyId(propertyId))
                .thenReturn(reviews);

        mockMvc.perform(get("/api/review")
                .param("propertyId", propertyId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andReturn();

        verify(reviewRestService, times(1)).getAllReviewsByPropertyId(propertyId);
    }

    // ❌ GET ALL REVIEWS - GAGAL (Missing Parameter)
    @Test
    @DisplayName("❌ Get All Reviews - Missing Parameters")
    void testGetAllReviews_MissingParameters() throws Exception {
        mockMvc.perform(get("/api/review")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is4xxClientError())
                .andReturn();

        verify(reviewRestService, never()).getAllReviewsByPropertyId(any());
    }

    // ✅ GET ALL REVIEWS - Empty List
    @Test
    @DisplayName("✅ Get All Reviews - Empty List")
    void testGetAllReviews_EmptyList() throws Exception {
        when(reviewRestService.getAllReviewsByPropertyId(propertyId))
                .thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/review")
                .param("propertyId", propertyId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(0))
                .andReturn();

        verify(reviewRestService, times(1)).getAllReviewsByPropertyId(propertyId);
    }

    // ✅ GET REVIEW BY ID - BERHASIL
    @Test
    @DisplayName("✅ Get Review By ID - Success")
    void testGetReviewById_Success() throws Exception {
        when(reviewRestService.getReviewById(reviewId))
                .thenReturn(sampleReview);

        mockMvc.perform(get("/api/review/{id}", reviewId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.reviewId").value(reviewId.toString()))
                .andReturn();

        verify(reviewRestService, times(1)).getReviewById(reviewId);
    }

    // ❌ GET REVIEW BY ID - GAGAL (Not Found)
    @Test
    @DisplayName("❌ Get Review By ID - Not Found")
    void testGetReviewById_NotFound() throws Exception {
        when(reviewRestService.getReviewById(reviewId))
                .thenThrow(new RuntimeException("Review not found"));

        mockMvc.perform(get("/api/review/{id}", reviewId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is4xxClientError())
                .andReturn();

        verify(reviewRestService, times(1)).getReviewById(reviewId);
    }

    // ✅ CREATE REVIEW - BERHASIL
    @Test
    @DisplayName("✅ Create Review - Success")
    void testCreateReview_Success() throws Exception {
        when(reviewRestService.createReview(any(CreateReviewRequestDTO.class)))
                .thenReturn(sampleReview);

        String requestBody = objectMapper.writeValueAsString(createReviewRequest);

        mockMvc.perform(post("/api/review/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andReturn();

        verify(reviewRestService, times(1)).createReview(any(CreateReviewRequestDTO.class));
    }

    // ❌ CREATE REVIEW - GAGAL (Missing Booking ID)
    @Test
    @DisplayName("❌ Create Review - Missing Booking ID")
    void testCreateReview_MissingBookingId() throws Exception {
        CreateReviewRequestDTO invalidRequest = CreateReviewRequestDTO.builder()
                .cleanlinessRating(5)
                .facilityRating(4)
                .serviceRating(4)
                .valueRating(5)
                .comment("Good place")
                .build();

        String requestBody = objectMapper.writeValueAsString(invalidRequest);

        mockMvc.perform(post("/api/review/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().is4xxClientError())
                .andReturn();

        verify(reviewRestService, never()).createReview(any());
    }

    // ❌ CREATE REVIEW - GAGAL (Invalid Rating Out of Range)
    @Test
    @DisplayName("❌ Create Review - Invalid Rating (Out of Range)")
    void testCreateReview_InvalidRating() throws Exception {
        CreateReviewRequestDTO invalidRequest = CreateReviewRequestDTO.builder()
                .bookingId(bookingId)
                .cleanlinessRating(10)  // Invalid: > 5
                .facilityRating(4)
                .serviceRating(4)
                .valueRating(5)
                .comment("Good place")
                .build();

        String requestBody = objectMapper.writeValueAsString(invalidRequest);

        mockMvc.perform(post("/api/review/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().is4xxClientError())
                .andReturn();

        verify(reviewRestService, never()).createReview(any());
    }

    // ❌ CREATE REVIEW - GAGAL (Missing Comment)
    @Test
    @DisplayName("❌ Create Review - Missing Comment")
    void testCreateReview_MissingComment() throws Exception {
        CreateReviewRequestDTO invalidRequest = CreateReviewRequestDTO.builder()
                .bookingId(bookingId)
                .cleanlinessRating(5)
                .facilityRating(4)
                .serviceRating(4)
                .valueRating(5)
                .build();

        String requestBody = objectMapper.writeValueAsString(invalidRequest);

        mockMvc.perform(post("/api/review/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().is4xxClientError())
                .andReturn();

        verify(reviewRestService, never()).createReview(any());
    }

    // ❌ CREATE REVIEW - GAGAL (Comment Too Long)
    @Test
    @DisplayName("❌ Create Review - Comment Too Long (>255 chars)")
    void testCreateReview_CommentTooLong() throws Exception {
        String longComment = "a".repeat(300);

        CreateReviewRequestDTO invalidRequest = CreateReviewRequestDTO.builder()
                .bookingId(bookingId)
                .cleanlinessRating(5)
                .facilityRating(4)
                .serviceRating(4)
                .valueRating(5)
                .comment(longComment)
                .build();

        String requestBody = objectMapper.writeValueAsString(invalidRequest);

        mockMvc.perform(post("/api/review/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().is4xxClientError())
                .andReturn();

        verify(reviewRestService, never()).createReview(any());
    }

    // ❌ CREATE REVIEW - GAGAL (Service Exception - Booking Not Found)
    @Test
    @DisplayName("❌ Create Review - Service Exception (Booking Not Found)")
    void testCreateReview_BookingNotFound() throws Exception {
        when(reviewRestService.createReview(any(CreateReviewRequestDTO.class)))
                .thenThrow(new RuntimeException("Accommodation booking not found"));

        String requestBody = objectMapper.writeValueAsString(createReviewRequest);

        mockMvc.perform(post("/api/review/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().is4xxClientError())
                .andReturn();

        verify(reviewRestService, times(1)).createReview(any(CreateReviewRequestDTO.class));
    }

    // ❌ CREATE REVIEW - GAGAL (Review Already Exists)
    @Test
    @DisplayName("❌ Create Review - Review Already Exists")
    void testCreateReview_AlreadyExists() throws Exception {
        when(reviewRestService.createReview(any(CreateReviewRequestDTO.class)))
                .thenThrow(new RuntimeException("Review already exists"));

        String requestBody = objectMapper.writeValueAsString(createReviewRequest);

        mockMvc.perform(post("/api/review/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().is4xxClientError())
                .andReturn();

        verify(reviewRestService, times(1)).createReview(any(CreateReviewRequestDTO.class));
    }

    // ✅ CREATE REVIEW - Minimum Valid Ratings
    @Test
    @DisplayName("✅ Create Review - Minimum Valid Ratings")
    void testCreateReview_MinimumRatings() throws Exception {
        CreateReviewRequestDTO minRequest = CreateReviewRequestDTO.builder()
                .bookingId(bookingId)
                .cleanlinessRating(1)
                .facilityRating(1)
                .serviceRating(1)
                .valueRating(1)
                .comment("Not bad")
                .build();

        when(reviewRestService.createReview(any(CreateReviewRequestDTO.class)))
                .thenReturn(sampleReview);

        String requestBody = objectMapper.writeValueAsString(minRequest);

        mockMvc.perform(post("/api/review/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andReturn();

        verify(reviewRestService, times(1)).createReview(any(CreateReviewRequestDTO.class));
    }

    // ✅ CREATE REVIEW - Maximum Valid Ratings
    @Test
    @DisplayName("✅ Create Review - Maximum Valid Ratings")
    void testCreateReview_MaximumRatings() throws Exception {
        CreateReviewRequestDTO maxRequest = CreateReviewRequestDTO.builder()
                .bookingId(bookingId)
                .cleanlinessRating(5)
                .facilityRating(5)
                .serviceRating(5)
                .valueRating(5)
                .comment("Perfect!")
                .build();

        when(reviewRestService.createReview(any(CreateReviewRequestDTO.class)))
                .thenReturn(sampleReview);

        String requestBody = objectMapper.writeValueAsString(maxRequest);

        mockMvc.perform(post("/api/review/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andReturn();

        verify(reviewRestService, times(1)).createReview(any(CreateReviewRequestDTO.class));
    }
}