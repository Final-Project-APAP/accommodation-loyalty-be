package apap.ti._5.accomodation_2306222771_be.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import apap.ti._5.accomodation_2306222771_be.model.AccommodationBooking;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import java.util.UUID;

public interface AccommodationBookingRepository extends JpaRepository<AccommodationBooking, Integer> {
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

   @Query("SELECT u FROM AccommodationBooking u WHERE " +
           "LOWER(u.bookingId) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.room.roomType.property.propertyName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<AccommodationBooking> findBookingBySearch(@Param("searchTerm") String searchTerm);

    List<AccommodationBooking> findByCustomerIdOrderByCreatedDateDesc(UUID customerId);

       @Query("SELECT ab FROM AccommodationBooking ab " +
           "JOIN ab.room r " +
           "JOIN r.roomType rt " +
           "JOIN rt.property p " +
           "WHERE p.ownerId = :ownerId " +
           "ORDER BY ab.createdDate DESC")
       List<AccommodationBooking> findByPropertyOwnerId(@Param("ownerId") UUID ownerId);
}
