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
@Table(name = "review")
public class Review {
    @Id
    @GeneratedValue(generator = "system-uuid")
    @Column(name = "review_id", nullable = false, updatable = false)
    private UUID reviewId;

    @Column(name = "accommodation_id", nullable = false)
    private String accommodationId;

    @Column(name = "cleanliness", nullable = false)
    private int cleanliness;

    @Column(name = "facility", nullable = false)
    private int facility;

    @Column(name = "service", nullable = false)
    private int service;

    @Column(name = "value", nullable = false)
    private int value;

    @Column(name = "comment", nullable = false)
    private String comment;

    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;
}
