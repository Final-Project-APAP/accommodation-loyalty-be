package apap.ti._5.accomodation_2306222771_be.restcontroller;

import apap.ti._5.accomodation_2306222771_be.restdto.BaseResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.response.accomodationbooking.*;
import apap.ti._5.accomodation_2306222771_be.restservice.*;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class AccommodationBookingRestController {

    public static final String BOOKING_DETAIL = "/{id}";

    private final AccommodationBookingRestService accommodationBookingRestService;

    public AccommodationBookingRestController(AccommodationBookingRestService accommodationBookingRestService) {
        this.accommodationBookingRestService = accommodationBookingRestService;
    }

    @GetMapping()
    public ResponseEntity<BaseResponseDTO<List<AccommodationBookingResponseDTO>>> getAllAccommodationBookings(@RequestParam(required = false) Integer status, @RequestParam(required = false) String search) {
        var baseResponseDTO = new BaseResponseDTO<List<AccommodationBookingResponseDTO>>();

        List<AccommodationBookingResponseDTO> bookings;

        if (status != null && search != null) {
            bookings = accommodationBookingRestService.getAccommodationBookingByStatusAndSearch(status, search);
        }

        else if (status != null) {
            bookings = accommodationBookingRestService.getAccommodationBookingByStatus(status);
        }

        else if (search != null) {
            bookings = accommodationBookingRestService.getAccommodationBookingBySearch(search);
        }

        else {
            bookings = accommodationBookingRestService.getAllAccommodationBooking();
        }

        baseResponseDTO.setData(bookings);
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setMessage("Bookings retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @GetMapping(BOOKING_DETAIL)
    public ResponseEntity<BaseResponseDTO<AccommodationBookingDetailResponseDTO>> getAccommodationBookingDetailById(@PathVariable String id) {
        var baseResponseDTO = new BaseResponseDTO<AccommodationBookingDetailResponseDTO>();
        
        try {
            AccommodationBookingDetailResponseDTO bookingDetail = accommodationBookingRestService.getAccommodationBookingDetailByBookingId(id);
    
            baseResponseDTO.setData(bookingDetail);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Booking detail retrieved successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
    }
}
