package apap.ti._5.accomodation_2306222771_be.restservice;

import java.util.List;

import apap.ti._5.accomodation_2306222771_be.model.AccommodationBooking;
import apap.ti._5.accomodation_2306222771_be.restdto.response.accomodationbooking.AccommodationBookingDetailResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.response.accomodationbooking.AccommodationBookingResponseDTO;

public interface AccommodationBookingRestService {
    List<AccommodationBookingResponseDTO> getAllAccommodationBooking();

    int totalAccommodationBooking();

    AccommodationBookingResponseDTO convertToDto(AccommodationBooking accommodationBooking);

    List<AccommodationBookingResponseDTO> getAccommodationBookingByStatus(int status);

    List<AccommodationBookingResponseDTO> getAccommodationBookingBySearch(String search);

    List<AccommodationBookingResponseDTO> getAccommodationBookingByStatusAndSearch(int status, String search);

    AccommodationBookingDetailResponseDTO getAccommodationBookingDetailByBookingId(String bookingId);
}
