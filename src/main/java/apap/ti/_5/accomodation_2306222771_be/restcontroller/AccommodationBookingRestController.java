package apap.ti._5.accomodation_2306222771_be.restcontroller;

import apap.ti._5.accomodation_2306222771_be.restdto.BaseResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.accommodationbooking.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.accomodationbooking.*;
import apap.ti._5.accomodation_2306222771_be.restservice.*;
import jakarta.validation.Valid;
import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class AccommodationBookingRestController {

    public static final String BOOKING_DETAIL = "/{id}";
    public static final String BOOKING_CREATE = "/create";
    public static final String BOOKING_CREATE_ID = "/create/{id}";
    public static final String BOOKING_UPDATE_DETAIL = "/update/{id}";
    public static final String BOOKING_UPDATE = "/update";
    public static final String BOOKING_PAY = "/status/pay";
    public static final String BOOKING_CANCEL = "/status/cancel";
    public static final String BOOKING_REFUND = "/status/refund";
    public static final String BOOKING_STATISTIC = "/chart";

    private final AccommodationBookingRestService accommodationBookingRestService;
    private final AccommodationBookingRepository accommodationBookingRepository;

    public AccommodationBookingRestController(AccommodationBookingRestService accommodationBookingRestService, AccommodationBookingRepository accommodationBookingRepository) {
        this.accommodationBookingRepository = accommodationBookingRepository;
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

    @GetMapping(BOOKING_CREATE)
    public ResponseEntity<BaseResponseDTO<List<PropertyOptionDTO>>> getCreateBookingForm() {
        var baseResponseDTO = new BaseResponseDTO<List<PropertyOptionDTO>>();
        
        try {
            List<PropertyOptionDTO> properties = accommodationBookingRestService.getAvailableProperties();
            
            baseResponseDTO.setData(properties);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Available properties retrieved successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/roomtypes/{propertyId}")
    public ResponseEntity<BaseResponseDTO<List<RoomTypeOptionDTO>>> getRoomTypesByProperty(@PathVariable String propertyId) {
        var baseResponseDTO = new BaseResponseDTO<List<RoomTypeOptionDTO>>();
        
        try {
            List<RoomTypeOptionDTO> roomTypes = accommodationBookingRestService.getRoomTypesByProperty(propertyId);
            
            baseResponseDTO.setData(roomTypes);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Room types retrieved successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/rooms/{roomTypeId}")
    public ResponseEntity<BaseResponseDTO<List<RoomOptionDTO>>> getAvailableRooms(
            @PathVariable String roomTypeId,
            @RequestParam LocalDate checkIn,
            @RequestParam LocalDate checkOut, 
            @RequestParam(required = false) String excludeBookingId) {
        
        var baseResponseDTO = new BaseResponseDTO<List<RoomOptionDTO>>();
        
        try {
            List<RoomOptionDTO> rooms = accommodationBookingRestService.getAvailableRooms(roomTypeId, checkIn, checkOut, excludeBookingId);
            
            baseResponseDTO.setData(rooms);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Available rooms retrieved successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping(BOOKING_CREATE)
    public ResponseEntity<BaseResponseDTO<AccommodationBookingResponseDTO>> createBooking(
            @Valid @RequestBody CreateAccommodationBookingRequestDTO dto) {
        
        var baseResponseDTO = new BaseResponseDTO<AccommodationBookingResponseDTO>();
        
        try {
            AccommodationBookingResponseDTO booking = accommodationBookingRestService.createBooking(dto);
            
            baseResponseDTO.setData(booking);
            baseResponseDTO.setStatus(HttpStatus.CREATED.value());
            baseResponseDTO.setMessage("Booking created successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping(BOOKING_CREATE_ID)
    public ResponseEntity<BaseResponseDTO<CreateAccommodationBookingDetailDTO>> getCreateBookingForm(@PathVariable String id) {
        var baseResponseDTO = new BaseResponseDTO<CreateAccommodationBookingDetailDTO>();
        
        try {
            CreateAccommodationBookingDetailDTO booking = accommodationBookingRestService.getRoomDetail(id);

            baseResponseDTO.setData(booking);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Booking retrieved successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping(BOOKING_UPDATE_DETAIL)
    public ResponseEntity<BaseResponseDTO<AccommodationBookingDetailResponseDTO>> getAccommodationBookingDetailUpdate(@PathVariable String id) {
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

    @PutMapping(BOOKING_UPDATE)
    public ResponseEntity<BaseResponseDTO<AccommodationBookingDetailResponseDTO>> updateAccommodationBooking(
            @Valid @RequestBody UpdateAccommodationBookingRequestDTO dto) {
        var baseResponseDTO = new BaseResponseDTO<AccommodationBookingDetailResponseDTO>();
        
        try {
            AccommodationBookingDetailResponseDTO updatedBooking = accommodationBookingRestService.updateAccommodationBooking(dto);
            
            baseResponseDTO.setData(updatedBooking);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Booking updated successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping(BOOKING_PAY)
    public ResponseEntity<BaseResponseDTO<AccommodationBookingDetailResponseDTO>> payBooking(
            @Valid @RequestBody PaymentStatusAccommodationBookingDTO dto, @RequestHeader("x-api-key") String apiKey) {

        var baseResponseDTO = new BaseResponseDTO<AccommodationBookingDetailResponseDTO>();

        try {
            AccommodationBookingDetailResponseDTO updatedBooking = accommodationBookingRestService.payAccommodationBooking(dto);

            baseResponseDTO.setData(updatedBooking);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Payment status updated successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping(BOOKING_CANCEL)
    public ResponseEntity<BaseResponseDTO<AccommodationBookingDetailResponseDTO>> cancelBooking(
            @Valid @RequestBody PaymentStatusAccommodationBookingDTO dto, @RequestHeader("x-api-key") String apiKey) {

        var baseResponseDTO = new BaseResponseDTO<AccommodationBookingDetailResponseDTO>();

        try {
            AccommodationBookingDetailResponseDTO cancelledBooking = accommodationBookingRestService.cancelAccommodationBooking(dto);

            baseResponseDTO.setData(cancelledBooking);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Booking cancelled successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    // @PutMapping(BOOKING_REFUND)
    // public ResponseEntity<BaseResponseDTO<AccommodationBookingDetailResponseDTO>> refundBooking(
    //         @Valid @RequestBody PaymentStatusAccommodationBookingDTO dto) {
    //     var baseResponseDTO = new BaseResponseDTO<AccommodationBookingDetailResponseDTO>();

    //     try {
    //         AccommodationBookingDetailResponseDTO refundBooking = accommodationBookingRestService.refundAccommodationBooking(dto);

    //         baseResponseDTO.setData(refundBooking);
    //         baseResponseDTO.setStatus(HttpStatus.OK.value());
    //         baseResponseDTO.setMessage("Booking refunded successfully");
    //         baseResponseDTO.setTimestamp(new Date());
    //         return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    //     } catch (RuntimeException e) {
    //         baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
    //         baseResponseDTO.setMessage(e.getMessage());
    //         baseResponseDTO.setTimestamp(new Date());
    //         return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
    //     }
    // }

    // Tambahkan endpoint untuk manual trigger
    @PostMapping("/admin/process-status")
    public ResponseEntity<BaseResponseDTO<String>> processAllBookingStatus() {
        var baseResponseDTO = new BaseResponseDTO<String>();
        
        try {
            // Ambil semua booking aktif
            List<AccommodationBooking> activeBookings = accommodationBookingRepository.findAll()
                    .stream()
                    .filter(booking -> booking.getStatus() == 0 || booking.getStatus() == 1 || booking.getStatus() == 3)
                    .toList();
            
            int processedCount = 0;
            
            for (var booking : activeBookings) {
                try {
                    PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
                            .bookingAccommmodationId(booking.getBookingId())
                            .build();
                    
                    accommodationBookingRestService.checkPaymentAccommodationBooking(dto);
                    processedCount++;
                } catch (Exception e) {
                    // Log error but continue processing other bookings
                }
            }
            
            baseResponseDTO.setData("Processed " + processedCount + " bookings");
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Status update completed");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping(BOOKING_STATISTIC)
    public ResponseEntity<BaseResponseDTO<List<StatisticResponseDTO>>> getAllAccommodationBookingStatistic(@RequestParam(required = true) Integer month, @RequestParam(required = true) Integer year) {
        var baseResponseDTO = new BaseResponseDTO<List<StatisticResponseDTO>>();

        List<StatisticResponseDTO> dataStatistic = accommodationBookingRestService.getIncomeStatistic(month, year);

        baseResponseDTO.setData(dataStatistic);
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setMessage("Bookings retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }
}
