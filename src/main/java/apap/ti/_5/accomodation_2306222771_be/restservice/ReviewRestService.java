package apap.ti._5.accomodation_2306222771_be.restservice;

import java.util.List;
import java.util.UUID;

import apap.ti._5.accomodation_2306222771_be.model.AccommodationReview;
import apap.ti._5.accomodation_2306222771_be.restdto.response.review.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.review.*;

public interface ReviewRestService {
    List<ReviewResponseDTO> getAllReviewsByPropertyId(String propertyId);

    ReviewResponseDTO getReviewById(UUID reviewId);

    ReviewResponseDTO createReview(CreateReviewRequestDTO createReviewRequestDTO);

    List<ReviewResponseDTO> getAllReviewsByUserProfileId(UUID userProfileId);

    ReviewResponseDTO convertToDto(AccommodationReview accommodationReview);
}
