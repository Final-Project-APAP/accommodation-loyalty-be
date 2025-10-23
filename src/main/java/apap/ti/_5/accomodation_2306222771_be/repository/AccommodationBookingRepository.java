package apap.ti._5.accomodation_2306222771_be.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.accomodation_2306222771_be.model.AccommodationBooking;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccommodationBookingRepository extends JpaRepository<AccommodationBooking, String> {
    @Override
    List<AccommodationBooking> findAll();
}
