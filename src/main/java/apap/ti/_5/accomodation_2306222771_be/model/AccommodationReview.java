package apap.ti._5.accomodation_2306222771_be.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(name = "accommodation_review")
public class AccommodationReview {
    @Id
    @GeneratedValue(generator = "system-uuid")
    @Column(name = "review_id", nullable = false, updatable = false)
    private UUID reviewId;

    @Column(name = "booking_id", nullable = false)
    private String bookingId;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "overall_rating", nullable = false)
    private double overallRating;

    @Column(name = "cleanliness_rating", nullable = false)
    private int cleanlinessRating;

    @Column(name = "facility_rating", nullable = false)
    private int facilityRating;

    @Column(name = "service_rating", nullable = false)
    private int serviceRating;

    @Column(name = "value_rating", nullable = false)
    private int valueRating;

    @Column(name = "comment", nullable = false)
    private String comment;

    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;
}
