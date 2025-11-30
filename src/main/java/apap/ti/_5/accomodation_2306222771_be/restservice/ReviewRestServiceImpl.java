package apap.ti._5.accomodation_2306222771_be.restservice;

import java.time.LocalDateTime;
import java.util.List;


import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.review.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.review.*;
import apap.ti._5.accomodation_2306222771_be.security.jwt.JwtUtils;
import java.util.UUID;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class ReviewRestServiceImpl implements ReviewRestService {
    private final AccommodationReviewRepository accommodationReviewRepository;
    private final AccommodationBookingRepository accommodationBookingRepository;

    public ReviewRestServiceImpl(AccommodationReviewRepository accommodationReviewRepository, AccommodationBookingRepository accommodationBookingRepository) {
        this.accommodationReviewRepository = accommodationReviewRepository;
        this.accommodationBookingRepository = accommodationBookingRepository;
    }

    @Override
    public ReviewResponseDTO convertToDto(AccommodationReview accommodationReview) {
        if (accommodationReview == null) {
            return null;
        }

        AccommodationBooking accommodationBooking = accommodationBookingRepository.findByBookingId(accommodationReview.getBookingId())
            .orElseThrow(() -> new RuntimeException("Accommodation booking with ID " + accommodationReview.getBookingId() + " not found"));

        return ReviewResponseDTO.builder()
            .reviewId(accommodationReview.getReviewId().toString())
            .accommodationId(accommodationReview.getBookingId())
            .overallRating(accommodationReview.getOverallRating())
            .cleanliness(accommodationReview.getCleanlinessRating())
            .facility(accommodationReview.getFacilityRating())
            .service(accommodationReview.getServiceRating())
            .value(accommodationReview.getValueRating())
            .comment(accommodationReview.getComment())
            .createdDate(accommodationReview.getCreatedDate())
            .customerId(JwtUtils.getCurrentUserId().toString())
            .propertyId(accommodationBooking.getRoom().getRoomType().getProperty().getPropertyId())
            .build();
    }

    @Override
    public ReviewResponseDTO createReview(CreateReviewRequestDTO createReviewRequestDTO) {
        if (createReviewRequestDTO == null) {
            throw new RuntimeException("CreateReviewRequestDTO cannot be null");
        }

        if (!JwtUtils.isCustomer()) {
            throw new RuntimeException("Access denied: Only customers can create reviews");
        }

        AccommodationBooking accommodationBooking = accommodationBookingRepository.findByBookingId(createReviewRequestDTO.getBookingId())
            .orElseThrow(() -> new RuntimeException("Accommodation booking with ID " + createReviewRequestDTO.getBookingId() + " not found"));

        if (!accommodationBooking.getCustomerId().equals(JwtUtils.getCurrentUserId())) {
            throw new RuntimeException("Access denied: You can only create reviews for your own bookings");
        }

        if (accommodationBooking.getStatus() != 1 || accommodationBooking.getCheckOutDate() == null || accommodationBooking.getCheckOutDate().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("Cannot create review: Booking must be completed to leave a review");
        }

        Optional<AccommodationReview> existingReview = accommodationReviewRepository.findByBookingId(createReviewRequestDTO.getBookingId());
    
        if (existingReview.isPresent()) {
            throw new RuntimeException("Review for booking ID " + createReviewRequestDTO.getBookingId() + " already exists");
        }

        Double overallRate = (
            createReviewRequestDTO.getCleanlinessRating() +
            createReviewRequestDTO.getFacilityRating() +
            createReviewRequestDTO.getServiceRating() +
            createReviewRequestDTO.getValueRating()
        ) / 4.0;
        
        AccommodationReview review = AccommodationReview.builder()
            .bookingId(createReviewRequestDTO.getBookingId())
            .customerId(JwtUtils.getCurrentUserId())
            .overallRating(overallRate)
            .cleanlinessRating(createReviewRequestDTO.getCleanlinessRating())
            .facilityRating(createReviewRequestDTO.getFacilityRating())
            .serviceRating(createReviewRequestDTO.getServiceRating())
            .valueRating(createReviewRequestDTO.getValueRating())
            .comment(createReviewRequestDTO.getComment())
            .createdDate(LocalDateTime.now())
            .build();
        
        AccommodationReview savedReview = accommodationReviewRepository.save(review);

        return convertToDto(savedReview);
    }

    @Override
    public List<ReviewResponseDTO> getAllReviewsByUserProfileId(UUID userProfileId) {
        if (!JwtUtils.isCustomer()) {
            throw new RuntimeException("Access denied: Only customers can view their reviews");
        }
        List<AccommodationReview> reviews = accommodationReviewRepository.findByCustomerId(userProfileId);
        return reviews.stream()
            .map(this::convertToDto)
            .toList();
    }

    @Override
    public List<ReviewResponseDTO> getAllReviewsByPropertyId(String propertyId) {
        if (!JwtUtils.isAccommodationOwner() && !JwtUtils.isSuperAdmin() && !JwtUtils.isCustomer()) {
            throw new RuntimeException("Access denied: Only accommodation owners, super admins, and customers can view reviews by property ID");
        }
        List<AccommodationReview> reviews = accommodationReviewRepository.findByPropertyId(propertyId);
        return reviews.stream()
            .map(this::convertToDto)
            .toList();
    }

    @Override
    public ReviewResponseDTO getReviewById(UUID reviewId) {
        if (!JwtUtils.isAccommodationOwner() && !JwtUtils.isSuperAdmin() && !JwtUtils.isCustomer()) {
            throw new RuntimeException("Access denied: Only accommodation owners, super admins, and customers can view reviews by property ID");
        }
        
        AccommodationReview review = accommodationReviewRepository.findByReviewId(reviewId);
        if (review == null) {
            throw new RuntimeException("Review with ID " + reviewId + " not found");
        }
        return convertToDto(review);
    }
}
