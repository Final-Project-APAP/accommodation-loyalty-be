package apap.ti._5.accomodation_2306222771_be.restservice;

import java.util.List;

import apap.ti._5.accomodation_2306222771_be.model.AccommodationBooking;
import apap.ti._5.accomodation_2306222771_be.restdto.request.accommodationbooking.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.accomodationbooking.*;

import java.time.LocalDate;

public interface AccommodationBookingRestService {
    List<AccommodationBookingResponseDTO> getAllAccommodationBooking();

    int totalAccommodationBooking();

    AccommodationBookingResponseDTO convertToDto(AccommodationBooking accommodationBooking);

    List<AccommodationBookingResponseDTO> getAccommodationBookingByStatus(int status);

    List<AccommodationBookingResponseDTO> getAccommodationBookingBySearch(String search);

    List<AccommodationBookingResponseDTO> getAccommodationBookingByStatusAndSearch(int status, String search);

    AccommodationBookingDetailResponseDTO getAccommodationBookingDetailByBookingId(String bookingId);

    List<PropertyOptionDTO> getAvailableProperties();

    List<RoomTypeOptionDTO> getRoomTypesByProperty(String propertyId);

    List<RoomOptionDTO> getAvailableRooms(String roomTypeId, LocalDate checkIn, LocalDate checkOut, String excludeBookingId);

    AccommodationBookingResponseDTO createBooking(CreateAccommodationBookingRequestDTO dto);

    CreateAccommodationBookingDetailDTO getRoomDetail(String roomId);

    AccommodationBookingDetailResponseDTO updateAccommodationBooking(UpdateAccommodationBookingRequestDTO dto);

    AccommodationBookingDetailResponseDTO payAccommodationBooking(PaymentStatusAccommodationBookingDTO dto);

    AccommodationBookingDetailResponseDTO cancelAccommodationBooking(PaymentStatusAccommodationBookingDTO dto);

    // AccommodationBookingDetailResponseDTO refundAccommodationBooking(PaymentStatusAccommodationBookingDTO dto);

    AccommodationBookingDetailResponseDTO checkPaymentAccommodationBooking(PaymentStatusAccommodationBookingDTO dto);

    List<StatisticResponseDTO> getIncomeStatistic(int month, int year);
}
