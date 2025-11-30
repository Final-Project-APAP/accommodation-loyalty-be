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
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(reviewRestController).build();
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();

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

    // ✅ GET ALL REVIEWS BY PROPERTY ID - SUCCESS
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
                .andExpect(jsonPath("$.data[0].reviewId").value(reviewId.toString()));

        verify(reviewRestService, times(1)).getAllReviewsByPropertyId(propertyId);
    }

    // // ✅ GET ALL REVIEWS BY CUSTOMER ID - SUCCESS
    // @Test
    // @DisplayName("✅ Get All Reviews By Customer ID - Success")
    // void testGetAllReviewsByCustomerId_Success() throws Exception {
    //     List<ReviewResponseDTO> reviews = List.of(sampleReview);
    //     when(reviewRestService.getAllReviewsByUserProfileId(customerId))
    //             .thenReturn(reviews);

    //     mockMvc.perform(get("/api/review")
    //             .param("customerId", customerId.toString())
    //             .contentType(MediaType.APPLICATION_JSON))
    //             .andExpect(status().isOk())
    //             .andExpect(jsonPath("$.status").value(200))
    //             .andExpect(jsonPath("$.data[0].reviewId").value(reviewId.toString()));  // ✅ CORRECT!

    //     verify(reviewRestService, times(1)).getAllReviewsByUserProfileId(customerId);
    // }

    // ✅ GET REVIEW BY ID - SUCCESS
    @Test
    @DisplayName("✅ Get Review By ID - Success")
    void testGetReviewById_Success() throws Exception {
        when(reviewRestService.getReviewById(reviewId))
                .thenReturn(sampleReview);

        mockMvc.perform(get("/api/review/{id}", reviewId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.reviewId").value(reviewId.toString()));

        verify(reviewRestService, times(1)).getReviewById(reviewId);
    }

    // ❌ GET REVIEW BY ID - NOT FOUND
    @Test
    @DisplayName("❌ Get Review By ID - Not Found")
    void testGetReviewById_NotFound() throws Exception {
        when(reviewRestService.getReviewById(reviewId))
                .thenThrow(new RuntimeException("Review not found"));

        mockMvc.perform(get("/api/review/{id}", reviewId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(reviewRestService, times(1)).getReviewById(reviewId);
    }

    // ✅ CREATE REVIEW - SUCCESS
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
                .andExpect(jsonPath("$.data.reviewId").value(reviewId.toString()));

        verify(reviewRestService, times(1)).createReview(any(CreateReviewRequestDTO.class));
    }

    // ❌ CREATE REVIEW - MISSING BOOKING ID (Validation)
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
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(reviewRestService, never()).createReview(any());
    }

    // ❌ CREATE REVIEW - MISSING COMMENT (Validation)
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
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(reviewRestService, never()).createReview(any());
    }

    // ❌ CREATE REVIEW - INVALID RATING (Validation)
    @Test
    @DisplayName("❌ Create Review - Invalid Rating Out of Range")
    void testCreateReview_InvalidRating() throws Exception {
        CreateReviewRequestDTO invalidRequest = CreateReviewRequestDTO.builder()
                .bookingId(bookingId)
                .cleanlinessRating(10) // Invalid: > 5
                .facilityRating(4)
                .serviceRating(4)
                .valueRating(5)
                .comment("Good place")
                .build();

        String requestBody = objectMapper.writeValueAsString(invalidRequest);

        mockMvc.perform(post("/api/review/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(reviewRestService, never()).createReview(any());
    }

    // ❌ CREATE REVIEW - COMMENT TOO LONG (Validation)
    @Test
    @DisplayName("❌ Create Review - Comment Too Long")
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
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(reviewRestService, never()).createReview(any());
    }

    // ❌ CREATE REVIEW - BOOKING NOT FOUND (Business Logic)
    @Test
    @DisplayName("❌ Create Review - Booking Not Found")
    void testCreateReview_BookingNotFound() throws Exception {
        when(reviewRestService.createReview(any(CreateReviewRequestDTO.class)))
                .thenThrow(new RuntimeException("Accommodation booking with ID " + bookingId + " not found"));

        String requestBody = objectMapper.writeValueAsString(createReviewRequest);

        mockMvc.perform(post("/api/review/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(reviewRestService, times(1)).createReview(any(CreateReviewRequestDTO.class));
    }

    // ❌ CREATE REVIEW - REVIEW ALREADY EXISTS (Business Logic)
    @Test
    @DisplayName("❌ Create Review - Review Already Exists")
    void testCreateReview_AlreadyExists() throws Exception {
        when(reviewRestService.createReview(any(CreateReviewRequestDTO.class)))
                .thenThrow(new RuntimeException("Review for booking ID " + bookingId + " already exists"));

        String requestBody = objectMapper.writeValueAsString(createReviewRequest);

        mockMvc.perform(post("/api/review/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(reviewRestService, times(1)).createReview(any(CreateReviewRequestDTO.class));
    }
}