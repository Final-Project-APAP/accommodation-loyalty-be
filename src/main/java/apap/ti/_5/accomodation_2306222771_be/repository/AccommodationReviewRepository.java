package apap.ti._5.accomodation_2306222771_be.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import apap.ti._5.accomodation_2306222771_be.model.AccommodationReview;
import java.util.UUID;

import java.util.List;
import java.util.Optional;

public interface AccommodationReviewRepository extends JpaRepository<AccommodationReview, UUID> {
    @Override
    List<AccommodationReview> findAll();

    List<AccommodationReview> findByCustomerId(UUID userProfileId);

    Optional<AccommodationReview> findByBookingId(String accommodationId);

    AccommodationReview findByReviewId(UUID reviewId);

    @Query("SELECT ar FROM AccommodationReview ar " +
           "WHERE ar.bookingId IN (" +
           "  SELECT ab.bookingId FROM AccommodationBooking ab " +
           "  JOIN ab.room r " +
           "  JOIN r.roomType rt " +
           "  JOIN rt.property p " +
           "  WHERE p.propertyId = :propertyId" +
           ")")
    List<AccommodationReview> findByPropertyId(@Param("propertyId") String propertyId);
}
