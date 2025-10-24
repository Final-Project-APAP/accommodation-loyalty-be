package apap.ti._5.accomodation_2306222771_be.restservice;

import java.util.List;
import apap.ti._5.accomodation_2306222771_be.model.AccommodationBooking;
public interface AccommodationBookingRestService {
    List<AccommodationBooking> getAllAccommodationBooking();

    int totalAccommodationBooking();
}
