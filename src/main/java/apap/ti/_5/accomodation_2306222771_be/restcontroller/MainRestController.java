package apap.ti._5.accomodation_2306222771_be.restcontroller;

import apap.ti._5.accomodation_2306222771_be.restdto.BaseResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restservice.*;
import jakarta.persistence.criteria.CriteriaBuilder.In;
import jakarta.validation.Valid;
import apap.ti._5.accomodation_2306222771_be.model.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.*;


@RestController
@RequestMapping("/api")
public class MainRestController {

    private final AccommodationBookingRestService accommodationBookingRestService;
    private final PropertyRestService propertyRestService;

    public MainRestController(AccommodationBookingRestService accommodationBookingRestService,
                              PropertyRestService propertyRestService
                              ) {
        this.accommodationBookingRestService = accommodationBookingRestService;
        this.propertyRestService = propertyRestService;
    }

    @GetMapping()
    public ResponseEntity<BaseResponseDTO<List<Integer>>> mainPage() {
        var baseResponseDTO = new BaseResponseDTO<List<Integer>>();

        List<Integer> result = new ArrayList<Integer>();

        Integer totalBooking = accommodationBookingRestService.totalAccommodationBooking();
        result.add(totalBooking);
    
        Integer totalProperty = propertyRestService.totalProperty();
        result.add(totalProperty);

        baseResponseDTO.setData(result);
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setMessage("Booking and property data retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }
}
