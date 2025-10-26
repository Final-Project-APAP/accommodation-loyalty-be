package apap.ti._5.accomodation_2306222771_be.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import apap.ti._5.accomodation_2306222771_be.model.AccommodationBooking;
import apap.ti._5.accomodation_2306222771_be.model.Property;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccommodationBookingRepository extends JpaRepository<AccommodationBooking, String> {
    @Override
    List<AccommodationBooking> findAll();
    
       Optional<AccommodationBooking> findByBookingId(String bookingId);

       List<AccommodationBooking> findByStatus(int status);

       List<AccommodationBooking> findByStatusAndBookingId(int status, String bookingId);

    @Query("SELECT COUNT(ab) FROM AccommodationBooking ab " +
           "JOIN ab.room r " +
           "JOIN r.roomType rt " +
           "JOIN rt.property p " +
           "WHERE p.propertyId = :propertyId " +
           "AND ab.status != 0 " +
           "AND ab.checkOutDate > :currentTime " +
           "AND ab.deletedAt IS NULL")
    long countActiveBookingsByPropertyId(@Param("propertyId") String propertyId, 
                                        @Param("currentTime") LocalDateTime currentTime);

}
