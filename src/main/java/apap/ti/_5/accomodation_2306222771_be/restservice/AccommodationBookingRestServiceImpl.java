package apap.ti._5.accomodation_2306222771_be.restservice;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.accomodationbooking.*;

import org.springframework.stereotype.Service;

@Service
public class AccommodationBookingRestServiceImpl implements AccommodationBookingRestService {

    private final AccommodationBookingRepository accommodationBookingRepository;
    private final RoomRepository roomRepository;

    public AccommodationBookingRestServiceImpl(AccommodationBookingRepository accommodationBookingRepository, RoomRepository roomRepository) {
        this.accommodationBookingRepository = accommodationBookingRepository;
        this.roomRepository = roomRepository;
    }

    
    private void createDummyBookings() {
        if (accommodationBookingRepository.count() == 0) {
            // Get rooms for bookings
            List<Room> rooms = roomRepository.findAll();
            
            if (!rooms.isEmpty()) {
                // Booking 1 - Active booking
                AccommodationBooking booking1 = AccommodationBooking.builder()
                        .bookingId("BK-2025-001")
                        .checkInDate(LocalDateTime.of(2025, 10, 28, 14, 0)) // Check-in tomorrow
                        .checkOutDate(LocalDateTime.of(2025, 10, 30, 12, 0)) // Check-out in 3 days
                        .totalDays(2)
                        .totalPrice(1000000) // 2 days * 500k
                        .status(1) // 1 = Active/Confirmed
                        .customerId(UUID.randomUUID())
                        .customerName("John Doe")
                        .customerEmail("john.doe@email.com")
                        .customerPhone("081234567890")
                        .isBreakfast(true)
                        .refund(0)
                        .extraPay(0)
                        .capacity(2)
                        .room(rooms.get(0)) // First available room
                        .createdDate(LocalDateTime.now().minusDays(1))
                        .updatedAt(LocalDateTime.now())
                        .build();

                // Booking 2 - Completed booking
                AccommodationBooking booking2 = AccommodationBooking.builder()
                        .bookingId("BK-2025-002")
                        .checkInDate(LocalDateTime.of(2025, 10, 20, 14, 0)) // Past check-in
                        .checkOutDate(LocalDateTime.of(2025, 10, 22, 12, 0)) // Past check-out
                        .totalDays(2)
                        .totalPrice(1500000) // 2 days * 750k (Deluxe room)
                        .status(2) // 2 = Completed
                        .customerId(UUID.randomUUID())
                        .customerName("Jane Smith")
                        .customerEmail("jane.smith@email.com")
                        .customerPhone("081298765432")
                        .isBreakfast(false)
                        .refund(0)
                        .extraPay(50000) // Extra service
                        .capacity(3)
                        .room(rooms.size() > 1 ? rooms.get(1) : rooms.get(0))
                        .createdDate(LocalDateTime.now().minusDays(10))
                        .updatedAt(LocalDateTime.now().minusDays(5))
                        .build();

                // Booking 3 - Cancelled booking
                AccommodationBooking booking3 = AccommodationBooking.builder()
                        .bookingId("BK-2025-003")
                        .checkInDate(LocalDateTime.of(2025, 11, 1, 14, 0)) // Future check-in
                        .checkOutDate(LocalDateTime.of(2025, 11, 3, 12, 0)) // Future check-out
                        .totalDays(2)
                        .totalPrice(1000000)
                        .status(0) // 0 = Cancelled
                        .customerId(UUID.randomUUID())
                        .customerName("Bob Johnson")
                        .customerEmail("bob.johnson@email.com")
                        .customerPhone("081387654321")
                        .isBreakfast(true)
                        .refund(800000) // Partial refund
                        .extraPay(0)
                        .capacity(2)
                        .room(rooms.size() > 2 ? rooms.get(2) : rooms.get(0))
                        .createdDate(LocalDateTime.now().minusDays(5))
                        .updatedAt(LocalDateTime.now().minusDays(2))
                        .build();

                // Booking 4 - Another active booking
                AccommodationBooking booking4 = AccommodationBooking.builder()
                        .bookingId("BK-2025-004")
                        .checkInDate(LocalDateTime.of(2025, 11, 5, 14, 0)) // Future booking
                        .checkOutDate(LocalDateTime.of(2025, 11, 8, 12, 0))
                        .totalDays(3)
                        .totalPrice(3750000) // 3 days * 1.25M (Villa rate)
                        .status(1) // 1 = Active/Confirmed
                        .customerId(UUID.randomUUID())
                        .customerName("Alice Brown")
                        .customerEmail("alice.brown@email.com")
                        .customerPhone("081456789012")
                        .isBreakfast(true)
                        .refund(0)
                        .extraPay(200000) // Spa service
                        .capacity(4)
                        .room(rooms.size() > 3 ? rooms.get(3) : rooms.get(0))
                        .createdDate(LocalDateTime.now().minusDays(3))
                        .updatedAt(LocalDateTime.now().minusDays(1))
                        .build();

                // Booking 5 - Checked-in booking
                AccommodationBooking booking5 = AccommodationBooking.builder()
                        .bookingId("BK-2025-005")
                        .checkInDate(LocalDateTime.of(2025, 10, 26, 14, 0)) // Yesterday (checked in)
                        .checkOutDate(LocalDateTime.of(2025, 10, 29, 12, 0)) // Tomorrow
                        .totalDays(3)
                        .totalPrice(2250000) // 3 days * 750k
                        .status(3) // 3 = Checked-in
                        .customerId(UUID.randomUUID())
                        .customerName("Charlie Wilson")
                        .customerEmail("charlie.wilson@email.com")
                        .customerPhone("081567890123")
                        .isBreakfast(true)
                        .refund(0)
                        .extraPay(100000) // Room service
                        .capacity(2)
                        .room(rooms.size() > 4 ? rooms.get(4) : rooms.get(0))
                        .createdDate(LocalDateTime.now().minusDays(7))
                        .updatedAt(LocalDateTime.now())
                        .build();

                accommodationBookingRepository.save(booking1);
                accommodationBookingRepository.save(booking2);
                accommodationBookingRepository.save(booking3);
                accommodationBookingRepository.save(booking4);
                accommodationBookingRepository.save(booking5);

                System.out.println("Dummy accommodation bookings created successfully!");
            } else {
                System.out.println("No rooms available. Please create properties and room types first.");
            }
        }
    }

    @Override
    public List<AccommodationBookingResponseDTO> getAllAccommodationBooking() {
        createDummyBookings();
        List<AccommodationBookingResponseDTO> bookings = new ArrayList<>();
        for (AccommodationBooking accommodationBooking : accommodationBookingRepository.findAll()) {
            bookings.add(convertToDto(accommodationBooking));
        }

        if (bookings.isEmpty()) {
            return null;
        }

        return bookings;
    }

    @Override
    public int totalAccommodationBooking() {
        List <AccommodationBooking> listAccommodationBooking = accommodationBookingRepository.findAll();

        if (listAccommodationBooking == null) {
            return 0;
        }

        return listAccommodationBooking.size();
    }

    @Override
    public AccommodationBookingResponseDTO convertToDto(AccommodationBooking accommodationBooking) {
        if (accommodationBooking == null) {
            return null;
        }

        return AccommodationBookingResponseDTO.builder()
                .bookingId(accommodationBooking.getBookingId())
                .propertyName(getPropertyFromRoom(accommodationBooking.getRoom()).getPropertyName())
                .roomName(accommodationBooking.getRoom().getName())
                .checkInDate(accommodationBooking.getCheckInDate())
                .checkOutDate(accommodationBooking.getCheckOutDate())
                .totalPrice(accommodationBooking.getTotalPrice())
                .status(accommodationBooking.getStatus())
                .build();
    }

    public Property getPropertyFromRoom(Room room) {
        return room.getRoomType().getProperty();
    }

    @Override
    public List<AccommodationBookingResponseDTO> getAccommodationBookingBySearch(String bookingId) {
        AccommodationBooking accommodationBooking = accommodationBookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Accommodation Booking with ID " + bookingId + " not found"));

        return List.of(convertToDto(accommodationBooking));
    }

    @Override
    public List<AccommodationBookingResponseDTO> getAccommodationBookingByStatus(int status) {
        List<AccommodationBookingResponseDTO> bookings = accommodationBookingRepository.findByStatus(status)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        return bookings;
    }

    @Override
    public List<AccommodationBookingResponseDTO> getAccommodationBookingByStatusAndSearch(int status, String bookingId) {
        List<AccommodationBookingResponseDTO> bookings = accommodationBookingRepository.findByStatusAndBookingId(status, bookingId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        return bookings;
    }

    @Override
    public AccommodationBookingDetailResponseDTO getAccommodationBookingDetailByBookingId(String bookingId) {
        AccommodationBooking accommodationBooking = accommodationBookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Accommodation Booking with ID " + bookingId + " not found"));

        return convertToDetailDto(accommodationBooking);
    }

    AccommodationBookingDetailResponseDTO convertToDetailDto(AccommodationBooking accommodationBooking) {
        if (accommodationBooking == null) {
            return null;
        }

        return AccommodationBookingDetailResponseDTO.builder()
                .bookingId(accommodationBooking.getBookingId())
                .propertyName(getPropertyFromRoom(accommodationBooking.getRoom()).getPropertyName())
                .roomName(accommodationBooking.getRoom().getName())
                .checkInDate(accommodationBooking.getCheckInDate())
                .checkOutDate(accommodationBooking.getCheckOutDate())
                .totalDays(accommodationBooking.getTotalDays())
                .totalPrice(accommodationBooking.getTotalPrice())
                .bookingStatus(accommodationBooking.getStatus())
                .customerName(accommodationBooking.getCustomerName())
                .customerEmail(accommodationBooking.getCustomerEmail())
                .customerPhone(accommodationBooking.getCustomerPhone())
                .customerId(accommodationBooking.getCustomerId())
                .createdAt(accommodationBooking.getCreatedDate())
                .updatedAt(accommodationBooking.getUpdatedAt())
                .isBreakfast(accommodationBooking.isBreakfast())
                .refund(accommodationBooking.getRefund())
                .extraPay(accommodationBooking.getExtraPay())
                .build();
    }
}
