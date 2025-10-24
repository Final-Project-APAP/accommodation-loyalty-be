package apap.ti._5.accomodation_2306222771_be.restservice;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.property.PropertyResponseDTO;

import org.springframework.stereotype.Service;

@Service
public class AccommodationBookingRestServiceImpl implements AccommodationBookingRestService {

    private final AccommodationBookingRepository accommodationBookingRepository;

    public AccommodationBookingRestServiceImpl(AccommodationBookingRepository accommodationBookingRepository) {
        this.accommodationBookingRepository = accommodationBookingRepository;
    }

    @Override
    public List<AccommodationBooking> getAllAccommodationBooking() {
        return accommodationBookingRepository.findAll();
    }

    @Override
    public int totalAccommodationBooking() {
        List <AccommodationBooking> listAccommodationBooking = accommodationBookingRepository.findAll();

        if (listAccommodationBooking == null) {
            return 0;
        }

        return listAccommodationBooking.size();
    }
}
