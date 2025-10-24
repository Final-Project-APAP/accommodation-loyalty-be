package apap.ti._5.accomodation_2306222771_be.restcontroller;

import apap.ti._5.accomodation_2306222771_be.restdto.BaseResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restservice.*;
import jakarta.validation.Valid;
import apap.ti._5.accomodation_2306222771_be.model.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/accommodation-booking")
public class AccommodationBookingRestController {

    private final AccommodationBookingRestService accommodationBookingRestService;

    public AccommodationBookingRestController(AccommodationBookingRestService accommodationBookingRestService) {
        this.accommodationBookingRestService = accommodationBookingRestService;
    }

    @GetMapping()
    public List<AccommodationBooking> getAllAccommodationBookings() {
        return accommodationBookingRestService.getAllAccommodationBooking();
    }
}
