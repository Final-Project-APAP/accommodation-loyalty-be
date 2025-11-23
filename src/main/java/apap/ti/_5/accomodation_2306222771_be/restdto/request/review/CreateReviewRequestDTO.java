package apap.ti._5.accomodation_2306222771_be.restdto.request.review;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateReviewRequestDTO {
    
    @NotBlank(message = "Booking ID is required")
    @Size(max = 100, message = "Booking ID must not exceed 100 characters")
    private String bookingId;
    
    @NotNull(message = "Cleanliness rating is required")
    @Min(value = 1, message = "Cleanliness rating must be at least 1")
    @Max(value = 5, message = "Cleanliness rating must not exceed 5")
    private Integer cleanlinessRating;
    
    @NotNull(message = "Facility rating is required")
    @Min(value = 1, message = "Facility rating must be at least 1")
    private Integer facilityRating;
    
    @NotNull(message = "Service rating is required")
    @Min(value = 1, message = "Service rating must be at least 1")
    private Integer serviceRating;

    @NotNull(message = "Value rating is required")
    @Min(value = 1, message = "Value rating must be at least 1")
    private Integer valueRating;

    @NotBlank(message = "Comment is required")
    @Size(max = 255, message = "Comment must not exceed 255 characters")
    private String comment;
}
