package apap.ti._5.accomodation_2306222771_be.restdto.response.review;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponseDTO {
    private String reviewId;
    private String accommodationId;
    private double overallRating;
    private int cleanliness;
    private int facility;
    private int service;
    private int value;
    private String comment;
    private LocalDateTime createdDate;
    private String customerId;
    private String propertyId;
}

