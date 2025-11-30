package apap.ti._5.accomodation_2306222771_be.restservice;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.review.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.review.*;
import apap.ti._5.accomodation_2306222771_be.security.jwt.JwtUtils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewRestServiceTest {

    @Mock
    private AccommodationReviewRepository accommodationReviewRepository;

    @Mock
    private AccommodationBookingRepository accommodationBookingRepository;

    @InjectMocks
    private ReviewRestServiceImpl reviewRestService;

    private UUID customerId;
    private UUID reviewId;
    private UUID propertyOwnerId;
    private String bookingId;
    private String propertyId;
    private String roomId;

    private AccommodationReview testReview;
    private AccommodationBooking testBooking;
    private Room testRoom;
    private RoomType testRoomType;
    private Property testProperty;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();
        reviewId = UUID.randomUUID();
        propertyOwnerId = UUID.randomUUID();
        bookingId = "BOOK-001";
        propertyId = "HOT-ABC-001";
        roomId = "HOT-ABC-001-101";

        testProperty = Property.builder()
                .propertyId(propertyId)
                .propertyName("Test Hotel")
                .type(1)
                .ownerId(propertyOwnerId)
                .activeStatus(1)
                .build();

        testRoomType = RoomType.builder()
                .roomTypeId("001-Deluxe-1")
                .name("Deluxe")
                .property(testProperty)
                .build();

        testRoom = Room.builder()
                .roomId(roomId)
                .name("101")
                .roomType(testRoomType)
                .build();

        testBooking = AccommodationBooking.builder()
                .bookingId(bookingId)
                .customerId(customerId)
                .room(testRoom)
                .status(1) // Completed
                .checkOutDate(LocalDateTime.now().minusDays(1)) // Past checkout
                .build();

        testReview = AccommodationReview.builder()
                .reviewId(reviewId)
                .bookingId(bookingId)
                .customerId(customerId)
                .overallRating(4.5)
                .cleanlinessRating(5)
                .facilityRating(4)
                .serviceRating(4)
                .valueRating(5)
                .comment("Great accommodation!")
                .createdDate(LocalDateTime.now())
                .build();
    }

    // ========== CREATE REVIEW TESTS ==========

    @Test
    @DisplayName("✅ Create Review - Valid Request")
    void testCreateReview_ValidRequest() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                    .bookingId(bookingId)
                    .cleanlinessRating(5)
                    .facilityRating(4)
                    .serviceRating(4)
                    .valueRating(5)
                    .comment("Great accommodation!")
                    .build();

            when(accommodationBookingRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(testBooking));
            when(accommodationReviewRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.empty()); // No existing review
            when(accommodationReviewRepository.save(any(AccommodationReview.class)))
                    .thenAnswer(invocation -> {
                        AccommodationReview review = invocation.getArgument(0);
                        review.setReviewId(reviewId);
                        return review;
                    });

            ReviewResponseDTO result = reviewRestService.createReview(request);

            assertNotNull(result);
            assertEquals(4.5, result.getOverallRating()); // (5+4+4+5)/4 = 4.5
            assertEquals(5, result.getCleanliness());
            assertEquals(4, result.getFacility());
            assertEquals(4, result.getService());
            assertEquals(5, result.getValue());
            assertEquals("Great accommodation!", result.getComment());
            assertEquals(propertyId, result.getPropertyId());

            verify(accommodationReviewRepository).save(any(AccommodationReview.class));
        }
    }

    @Test
    @DisplayName("✅ Create Review - All Ratings Equal")
    void testCreateReview_AllRatingsEqual() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                    .bookingId(bookingId)
                    .cleanlinessRating(3)
                    .facilityRating(3)
                    .serviceRating(3)
                    .valueRating(3)
                    .comment("Average accommodation")
                    .build();

            when(accommodationBookingRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(testBooking));
            when(accommodationReviewRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.empty());
            when(accommodationReviewRepository.save(any(AccommodationReview.class)))
                    .thenAnswer(invocation -> {
                        AccommodationReview review = invocation.getArgument(0);
                        review.setReviewId(reviewId);
                        return review;
                    });

            ReviewResponseDTO result = reviewRestService.createReview(request);

            assertNotNull(result);
            assertEquals(3.0, result.getOverallRating()); // (3+3+3+3)/4 = 3.0
        }
    }

    @Test
    @DisplayName("✅ Create Review - Different Rating Values")
    void testCreateReview_DifferentRatingValues() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                    .bookingId(bookingId)
                    .cleanlinessRating(5)
                    .facilityRating(3)
                    .serviceRating(2)
                    .valueRating(4)
                    .comment("Mixed experience")
                    .build();

            when(accommodationBookingRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(testBooking));
            when(accommodationReviewRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.empty());
            when(accommodationReviewRepository.save(any(AccommodationReview.class)))
                    .thenAnswer(invocation -> {
                        AccommodationReview review = invocation.getArgument(0);
                        review.setReviewId(reviewId);
                        return review;
                    });

            ReviewResponseDTO result = reviewRestService.createReview(request);

            assertNotNull(result);
            assertEquals(3.5, result.getOverallRating()); // (5+3+2+4)/4 = 3.5
        }
    }

    @Test
    @DisplayName("✅ Create Review - Minimum Ratings (All 1s)")
    void testCreateReview_MinimumRatings() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                    .bookingId(bookingId)
                    .cleanlinessRating(1)
                    .facilityRating(1)
                    .serviceRating(1)
                    .valueRating(1)
                    .comment("Poor accommodation")
                    .build();

            when(accommodationBookingRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(testBooking));
            when(accommodationReviewRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.empty());
            when(accommodationReviewRepository.save(any(AccommodationReview.class)))
                    .thenAnswer(invocation -> {
                        AccommodationReview review = invocation.getArgument(0);
                        review.setReviewId(reviewId);
                        return review;
                    });

            ReviewResponseDTO result = reviewRestService.createReview(request);

            assertNotNull(result);
            assertEquals(1.0, result.getOverallRating());
        }
    }

    @Test
    @DisplayName("✅ Create Review - Maximum Ratings (All 5s)")
    void testCreateReview_MaximumRatings() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                    .bookingId(bookingId)
                    .cleanlinessRating(5)
                    .facilityRating(5)
                    .serviceRating(5)
                    .valueRating(5)
                    .comment("Excellent!")
                    .build();

            when(accommodationBookingRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(testBooking));
            when(accommodationReviewRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.empty());
            when(accommodationReviewRepository.save(any(AccommodationReview.class)))
                    .thenAnswer(invocation -> {
                        AccommodationReview review = invocation.getArgument(0);
                        review.setReviewId(reviewId);
                        return review;
                    });

            ReviewResponseDTO result = reviewRestService.createReview(request);

            assertNotNull(result);
            assertEquals(5.0, result.getOverallRating());
        }
    }

    @Test
    @DisplayName("❌ Create Review - Not Customer")
    void testCreateReview_NotCustomer() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(false);

            CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                    .bookingId(bookingId)
                    .cleanlinessRating(5)
                    .facilityRating(4)
                    .serviceRating(4)
                    .valueRating(5)
                    .comment("Great!")
                    .build();

            assertThrows(RuntimeException.class, () -> 
                reviewRestService.createReview(request));

            verify(accommodationBookingRepository, never()).findByBookingId(anyString());
        }
    }

    @Test
    @DisplayName("❌ Create Review - Null Request")
    void testCreateReview_NullRequest() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);

            assertThrows(RuntimeException.class, () -> 
                reviewRestService.createReview(null));

            verify(accommodationBookingRepository, never()).findByBookingId(anyString());
        }
    }

    @Test
    @DisplayName("❌ Create Review - Booking Not Found")
    void testCreateReview_BookingNotFound() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                    .bookingId("INVALID-BOOKING")
                    .cleanlinessRating(5)
                    .facilityRating(4)
                    .serviceRating(4)
                    .valueRating(5)
                    .comment("Great!")
                    .build();

            when(accommodationBookingRepository.findByBookingId("INVALID-BOOKING"))
                    .thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> 
                reviewRestService.createReview(request));

            verify(accommodationReviewRepository, never()).save(any());
        }
    }

    @Test
    @DisplayName("❌ Create Review - Not Booking Owner")
    void testCreateReview_NotBookingOwner() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(UUID.randomUUID()); // Different customer

            CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                    .bookingId(bookingId)
                    .cleanlinessRating(5)
                    .facilityRating(4)
                    .serviceRating(4)
                    .valueRating(5)
                    .comment("Great!")
                    .build();

            when(accommodationBookingRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(testBooking)); // Different owner

            assertThrows(RuntimeException.class, () -> 
                reviewRestService.createReview(request));

            verify(accommodationReviewRepository, never()).save(any());
        }
    }

    @Test
    @DisplayName("❌ Create Review - Booking Not Completed")
    void testCreateReview_BookingNotCompleted() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                    .bookingId(bookingId)
                    .cleanlinessRating(5)
                    .facilityRating(4)
                    .serviceRating(4)
                    .valueRating(5)
                    .comment("Great!")
                    .build();

            AccommodationBooking incompleteBooking = AccommodationBooking.builder()
                    .bookingId(bookingId)
                    .customerId(customerId)
                    .room(testRoom)
                    .status(0) // Not completed
                    .checkOutDate(LocalDateTime.now().plusDays(1)) // Future checkout
                    .build();

            when(accommodationBookingRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(incompleteBooking));

            assertThrows(RuntimeException.class, () -> 
                reviewRestService.createReview(request));

            verify(accommodationReviewRepository, never()).save(any());
        }
    }

    @Test
    @DisplayName("❌ Create Review - Review Already Exists")
    void testCreateReview_ReviewAlreadyExists() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                    .bookingId(bookingId)
                    .cleanlinessRating(5)
                    .facilityRating(4)
                    .serviceRating(4)
                    .valueRating(5)
                    .comment("Great!")
                    .build();

            when(accommodationBookingRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(testBooking));
            when(accommodationReviewRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(testReview)); // Already exists

            assertThrows(RuntimeException.class, () -> 
                reviewRestService.createReview(request));

            verify(accommodationReviewRepository, never()).save(any());
        }
    }

    @Test
    @DisplayName("❌ Create Review - Booking Still Active (Checkout in Future)")
    void testCreateReview_BookingStillActive() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                    .bookingId(bookingId)
                    .cleanlinessRating(5)
                    .facilityRating(4)
                    .serviceRating(4)
                    .valueRating(5)
                    .comment("Great!")
                    .build();

            AccommodationBooking activeBooking = AccommodationBooking.builder()
                    .bookingId(bookingId)
                    .customerId(customerId)
                    .room(testRoom)
                    .status(1) // Completed status
                    .checkOutDate(LocalDateTime.now().plusDays(1)) // But checkout in future
                    .build();

            when(accommodationBookingRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(activeBooking));

            assertThrows(RuntimeException.class, () -> 
                reviewRestService.createReview(request));

            verify(accommodationReviewRepository, never()).save(any());
        }
    }

    // ========== CONVERT TO DTO TESTS ==========

    @Test
    @DisplayName("✅ Convert To DTO - All Fields Mapped")
    void testConvertToDto_AllFieldsMapped() {
        when(accommodationBookingRepository.findByBookingId(bookingId))
                .thenReturn(Optional.of(testBooking));

        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            ReviewResponseDTO result = reviewRestService.convertToDto(testReview);

            assertNotNull(result);
            assertEquals(reviewId.toString(), result.getReviewId());
            assertEquals(bookingId, result.getAccommodationId());
            assertEquals(4.5, result.getOverallRating());
            assertEquals(5, result.getCleanliness());
            assertEquals(4, result.getFacility());
            assertEquals(4, result.getService());
            assertEquals(5, result.getValue());
            assertEquals("Great accommodation!", result.getComment());
            assertNotNull(result.getCreatedDate());
            assertEquals(customerId.toString(), result.getCustomerId());
            assertEquals(propertyId, result.getPropertyId());
        }
    }

    @Test
    @DisplayName("❌ Convert To DTO - Null Review")
    void testConvertToDto_NullReview() {
        ReviewResponseDTO result = reviewRestService.convertToDto(null);
        assertNull(result);
    }

    @Test
    @DisplayName("❌ Convert To DTO - Booking Not Found")
    void testConvertToDto_BookingNotFound() {
        when(accommodationBookingRepository.findByBookingId(bookingId))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> 
            reviewRestService.convertToDto(testReview));
    }

    // ========== GET ALL REVIEWS BY CUSTOMER ID TESTS ==========

    @Test
    @DisplayName("✅ Get All Reviews By Customer ID - Single Review")
    void testGetAllReviewsByCustomerId_SingleReview() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            when(accommodationReviewRepository.findByCustomerId(customerId))
                    .thenReturn(Arrays.asList(testReview));
            when(accommodationBookingRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(testBooking));

            List<ReviewResponseDTO> result = reviewRestService.getAllReviewsByUserProfileId(customerId);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("Great accommodation!", result.get(0).getComment());
        }
    }

    @Test
    @DisplayName("✅ Get All Reviews By Customer ID - Multiple Reviews")
    void testGetAllReviewsByCustomerId_MultipleReviews() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            AccommodationReview review2 = AccommodationReview.builder()
                    .reviewId(UUID.randomUUID())
                    .bookingId("BOOK-002")
                    .customerId(customerId)
                    .overallRating(3.5)
                    .cleanlinessRating(4)
                    .facilityRating(3)
                    .serviceRating(3)
                    .valueRating(4)
                    .comment("Good accommodation")
                    .createdDate(LocalDateTime.now())
                    .build();

            AccommodationBooking booking2 = AccommodationBooking.builder()
                    .bookingId("BOOK-002")
                    .customerId(customerId)
                    .room(testRoom)
                    .status(1)
                    .checkOutDate(LocalDateTime.now().minusDays(1))
                    .build();

            when(accommodationReviewRepository.findByCustomerId(customerId))
                    .thenReturn(Arrays.asList(testReview, review2));
            when(accommodationBookingRepository.findByBookingId("BOOK-001"))
                    .thenReturn(Optional.of(testBooking));
            when(accommodationBookingRepository.findByBookingId("BOOK-002"))
                    .thenReturn(Optional.of(booking2));

            List<ReviewResponseDTO> result = reviewRestService.getAllReviewsByUserProfileId(customerId);

            assertNotNull(result);
            assertEquals(2, result.size());
        }
    }

    @Test
    @DisplayName("✅ Get All Reviews By Customer ID - Empty List")
    void testGetAllReviewsByCustomerId_EmptyList() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            when(accommodationReviewRepository.findByCustomerId(customerId))
                    .thenReturn(new ArrayList<>());

            List<ReviewResponseDTO> result = reviewRestService.getAllReviewsByUserProfileId(customerId);

            assertNotNull(result);
            assertEquals(0, result.size());
        }
    }

    @Test
    @DisplayName("❌ Get All Reviews By Customer ID - Not Customer")
    void testGetAllReviewsByCustomerId_NotCustomer() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(false);

            assertThrows(RuntimeException.class, () -> 
                reviewRestService.getAllReviewsByUserProfileId(customerId));

            verify(accommodationReviewRepository, never()).findByCustomerId(any());
        }
    }

    @Test
    @DisplayName("✅ Get All Reviews By Property ID - Empty List")
    void testGetAllReviewsByPropertyId_EmptyList() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);

            when(accommodationReviewRepository.findByPropertyId(propertyId))
                    .thenReturn(new ArrayList<>());

            List<ReviewResponseDTO> result = reviewRestService.getAllReviewsByPropertyId(propertyId);

            assertNotNull(result);
            assertEquals(0, result.size());
        }
    }

    @Test
    @DisplayName("❌ Get All Reviews By Property ID - Access Denied")
    void testGetAllReviewsByPropertyId_AccessDenied() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(false);

            assertThrows(RuntimeException.class, () -> 
                reviewRestService.getAllReviewsByPropertyId(propertyId));

            verify(accommodationReviewRepository, never()).findByPropertyId(anyString());
        }
    }

    // ========== GET REVIEW BY ID TESTS (FIXED) ==========

    @Test
    @DisplayName("✅ Get Review By ID - By Owner")
    void testGetReviewById_ByOwner() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            when(accommodationReviewRepository.findByReviewId(reviewId))
                    .thenReturn(testReview);
            when(accommodationBookingRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(testBooking));

            ReviewResponseDTO result = reviewRestService.getReviewById(reviewId);

            assertNotNull(result);
            assertEquals(reviewId.toString(), result.getReviewId());
            assertEquals("Great accommodation!", result.getComment());

            verify(accommodationReviewRepository).findByReviewId(reviewId);
        }
    }

    @Test
    @DisplayName("✅ Get Review By ID - By SuperAdmin")
    void testGetReviewById_BySuperAdmin() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            when(accommodationReviewRepository.findByReviewId(reviewId))
                    .thenReturn(testReview);
            when(accommodationBookingRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(testBooking));

            ReviewResponseDTO result = reviewRestService.getReviewById(reviewId);

            assertNotNull(result);
            assertEquals(reviewId.toString(), result.getReviewId());
        }
    }

    @Test
    @DisplayName("✅ Get Review By ID - By Customer")
    void testGetReviewById_ByCustomer() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            when(accommodationReviewRepository.findByReviewId(reviewId))
                    .thenReturn(testReview);
            when(accommodationBookingRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(testBooking));

            ReviewResponseDTO result = reviewRestService.getReviewById(reviewId);

            assertNotNull(result);
            assertEquals(reviewId.toString(), result.getReviewId());
        }
    }

    @Test
    @DisplayName("❌ Get Review By ID - Not Found")
    void testGetReviewById_NotFound() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);

            when(accommodationReviewRepository.findByReviewId(reviewId))
                    .thenReturn(null); // Not found

            assertThrows(RuntimeException.class, () -> 
                reviewRestService.getReviewById(reviewId));

            verify(accommodationReviewRepository).findByReviewId(reviewId);
        }
    }

    @Test
    @DisplayName("❌ Get Review By ID - Access Denied")
    void testGetReviewById_AccessDenied() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(false);

            assertThrows(RuntimeException.class, () -> 
                reviewRestService.getReviewById(reviewId));

            verify(accommodationReviewRepository, never()).findByReviewId(any());
        }
    }

    // ========== GET ALL REVIEWS BY PROPERTY - Different Property IDs (FIXED) ==========

    @Test
    @DisplayName("✅ Get All Reviews By Property - Different Property IDs")
    void testGetAllReviewsByPropertyId_DifferentProperties() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            // Review 1 from property 1
            when(accommodationReviewRepository.findByPropertyId(propertyId))
                    .thenReturn(Arrays.asList(testReview));
            when(accommodationBookingRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(testBooking));

            List<ReviewResponseDTO> result1 = reviewRestService.getAllReviewsByPropertyId(propertyId);

            // Review 2 from property 2 (different property)
            String otherPropertyId = "VIL-XYZ-002";
            
            Property otherProperty = Property.builder()
                    .propertyId(otherPropertyId)
                    .propertyName("Other Villa")
                    .type(2)
                    .ownerId(UUID.randomUUID())
                    .activeStatus(1)
                    .build();

            RoomType otherRoomType = RoomType.builder()
                    .roomTypeId("002-Standard-1")
                    .name("Standard")
                    .property(otherProperty)
                    .build();

            Room otherRoom = Room.builder()
                    .roomId(otherPropertyId + "-201")
                    .name("201")
                    .roomType(otherRoomType)
                    .build();

            AccommodationBooking otherBooking = AccommodationBooking.builder()
                    .bookingId("BOOK-002")
                    .customerId(UUID.randomUUID())
                    .room(otherRoom)
                    .status(1)
                    .checkOutDate(LocalDateTime.now().minusDays(1))
                    .build();

            AccommodationReview otherReview = AccommodationReview.builder()
                    .reviewId(UUID.randomUUID())
                    .bookingId("BOOK-002")
                    .customerId(UUID.randomUUID())
                    .overallRating(4.0)
                    .cleanlinessRating(4)
                    .facilityRating(4)
                    .serviceRating(4)
                    .valueRating(4)
                    .comment("Nice place")
                    .createdDate(LocalDateTime.now())
                    .build();

            when(accommodationReviewRepository.findByPropertyId(otherPropertyId))
                    .thenReturn(Arrays.asList(otherReview));
            when(accommodationBookingRepository.findByBookingId("BOOK-002"))
                    .thenReturn(Optional.of(otherBooking));

            List<ReviewResponseDTO> result2 = reviewRestService.getAllReviewsByPropertyId(otherPropertyId);

            // Verify different property IDs
            assertNotNull(result1);
            assertNotNull(result2);
            assertEquals(1, result1.size());
            assertEquals(1, result2.size());
            assertEquals(propertyId, result1.get(0).getPropertyId());
            assertEquals(otherPropertyId, result2.get(0).getPropertyId());
            assertNotEquals(result1.get(0).getPropertyId(), result2.get(0).getPropertyId());
        }
    }

    // ========== TIMESTAMP VALIDATION TESTS ==========

    @Test
    @DisplayName("✅ Create Review - Timestamps Set")
    void testCreateReview_TimestampsSet() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                    .bookingId(bookingId)
                    .cleanlinessRating(5)
                    .facilityRating(4)
                    .serviceRating(4)
                    .valueRating(5)
                    .comment("Excellent!")
                    .build();

            when(accommodationBookingRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(testBooking));
            when(accommodationReviewRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.empty());
            when(accommodationReviewRepository.save(any(AccommodationReview.class)))
                    .thenAnswer(invocation -> {
                        AccommodationReview review = invocation.getArgument(0);
                        assertNotNull(review.getCreatedDate());
                        review.setReviewId(reviewId);
                        return review;
                    });

            ReviewResponseDTO result = reviewRestService.createReview(request);

            assertNotNull(result);
            assertNotNull(result.getCreatedDate());
        }
    }

    @Test
    @DisplayName("✅ Create Review - Customer ID Preserved")
    void testCreateReview_CustomerIdPreserved() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                    .bookingId(bookingId)
                    .cleanlinessRating(5)
                    .facilityRating(4)
                    .serviceRating(4)
                    .valueRating(5)
                    .comment("Great!")
                    .build();

            when(accommodationBookingRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(testBooking));
            when(accommodationReviewRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.empty());
            when(accommodationReviewRepository.save(any(AccommodationReview.class)))
                    .thenAnswer(invocation -> {
                        AccommodationReview review = invocation.getArgument(0);
                        assertEquals(customerId, review.getCustomerId());
                        review.setReviewId(reviewId);
                        return review;
                    });

            ReviewResponseDTO result = reviewRestService.createReview(request);

            assertNotNull(result);
            assertEquals(customerId.toString(), result.getCustomerId());
        }
    }

    @Test
    @DisplayName("✅ Create Review - Booking ID Preserved")
    void testCreateReview_BookingIdPreserved() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                    .bookingId(bookingId)
                    .cleanlinessRating(5)
                    .facilityRating(4)
                    .serviceRating(4)
                    .valueRating(5)
                    .comment("Awesome!")
                    .build();

            when(accommodationBookingRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(testBooking));
            when(accommodationReviewRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.empty());
            when(accommodationReviewRepository.save(any(AccommodationReview.class)))
                    .thenAnswer(invocation -> {
                        AccommodationReview review = invocation.getArgument(0);
                        assertEquals(bookingId, review.getBookingId());
                        review.setReviewId(reviewId);
                        return review;
                    });

            ReviewResponseDTO result = reviewRestService.createReview(request);

            assertNotNull(result);
            assertEquals(bookingId, result.getAccommodationId());
        }
    }

    @Test
    @DisplayName("✅ Convert To DTO - Null Review Returns Null")
    void testConvertToDto_NullReviewReturnsNull() {
        ReviewResponseDTO result = reviewRestService.convertToDto(null);
        assertNull(result);
    }

    @Test
    @DisplayName("✅ Overall Rating Calculation - Fractional Result")
    void testOverallRatingCalculation_FractionalResult() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                    .bookingId(bookingId)
                    .cleanlinessRating(4)
                    .facilityRating(5)
                    .serviceRating(3)
                    .valueRating(5)
                    .comment("Good overall")
                    .build();

            when(accommodationBookingRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.of(testBooking));
            when(accommodationReviewRepository.findByBookingId(bookingId))
                    .thenReturn(Optional.empty());
            when(accommodationReviewRepository.save(any(AccommodationReview.class)))
                    .thenAnswer(invocation -> {
                        AccommodationReview review = invocation.getArgument(0);
                        review.setReviewId(reviewId);
                        return review;
                    });

            ReviewResponseDTO result = reviewRestService.createReview(request);

            assertNotNull(result);
            // (4+5+3+5)/4 = 17/4 = 4.25
            assertEquals(4.25, result.getOverallRating());
        }
    }
}
