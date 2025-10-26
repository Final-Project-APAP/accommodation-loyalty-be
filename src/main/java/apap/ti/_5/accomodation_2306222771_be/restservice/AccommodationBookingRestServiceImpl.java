package apap.ti._5.accomodation_2306222771_be.restservice;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.accomodationbooking.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.accommodationbooking.*;

import org.springframework.stereotype.Service;

@Service
public class AccommodationBookingRestServiceImpl implements AccommodationBookingRestService {

    private final AccommodationBookingRepository accommodationBookingRepository;
    private final RoomRepository roomRepository;
    private final PropertyRepository propertyRepository;
    private final RoomTypeRepository roomTypeRepository;

    public AccommodationBookingRestServiceImpl(AccommodationBookingRepository accommodationBookingRepository, RoomRepository roomRepository, PropertyRepository propertyRepository, RoomTypeRepository roomTypeRepository) {
        this.accommodationBookingRepository = accommodationBookingRepository;
        this.roomRepository = roomRepository;
        this.propertyRepository = propertyRepository;
        this.roomTypeRepository = roomTypeRepository;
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

    @Override
    public List<PropertyOptionDTO> getAvailableProperties() {
        List<Property> properties = propertyRepository.findAll();
        return properties.stream()
                .map(property -> PropertyOptionDTO.builder()
                        .propertyId(property.getPropertyId())
                        .propertyName(property.getPropertyName())
                        .address(property.getAddress())
                        .type(property.getType())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<RoomTypeOptionDTO> getRoomTypesByProperty(String propertyId) {
        List<RoomType> roomTypes = roomTypeRepository.findByPropertyPropertyId(propertyId);
        return roomTypes.stream()
                .map(roomType -> RoomTypeOptionDTO.builder()
                        .roomTypeId(roomType.getRoomTypeId())
                        .name(roomType.getName())
                        .price(roomType.getPrice())
                        .capacity(roomType.getCapacity())
                        .facility(roomType.getFacility())
                        .floor(roomType.getFloor())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<RoomOptionDTO> getAvailableRooms(String roomTypeId, LocalDate checkIn, LocalDate checkOut) {
        List<Room> rooms = roomRepository.findByRoomTypeRoomTypeId(roomTypeId);
        return rooms.stream()
                .filter(room -> isRoomAvailable(room, checkIn, checkOut))
                .map(room -> RoomOptionDTO.builder()
                        .roomId(room.getRoomId())
                        .name(room.getName())
                        .availabilityStatus(room.getAvailabilityStatus())
                        .price(room.getRoomType().getPrice())
                        .roomTypeName(room.getRoomType().getName())
                        .build())
                .collect(Collectors.toList());
    }

    private boolean isRoomAvailable(Room room, LocalDate checkIn, LocalDate checkOut) {
        if (room.getAvailabilityStatus() == 0 || room.getActiveRoom() == 0) {
            return false;
        }
        
        // Check maintenance period
        LocalDate maintenanceStart = room.getMaintenanceStart().toLocalDate();
        LocalDate maintenanceEnd = room.getMaintenanceEnd().toLocalDate();
        
        if (datesOverlap(checkIn, checkOut, maintenanceStart, maintenanceEnd)) {
            return false;
        }
        
        if (room.getListAccommodationBooking() != null) {
            for (AccommodationBooking booking : room.getListAccommodationBooking()) {

                if (booking.getStatus() == 0) {
                    continue;
                }
                
                LocalDate bookingCheckIn = booking.getCheckInDate().toLocalDate();
                LocalDate bookingCheckOut = booking.getCheckOutDate().toLocalDate();
                
                if (datesOverlap(checkIn, checkOut, bookingCheckIn, bookingCheckOut)) {
                    return false;
                }
            }
        }
        
        return true;
    }

    private boolean datesOverlap(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        return start1.isBefore(end2) && end1.isAfter(start2);
    }

    @Override
    public AccommodationBookingResponseDTO createBooking(CreateAccommodationBookingRequestDTO dto) {
        RoomType roomType = roomTypeRepository.findById(dto.getRoomTypeId()).get();
        Room room = roomRepository.findById(dto.getRoomId()).get();

        if (dto.getCheckIn().isAfter(dto.getCheckOut()) || dto.getCheckIn().isEqual(dto.getCheckOut())) {
            throw new RuntimeException("Check-in date must be before check-out date");
        }

        if (dto.getCapacity() > roomType.getCapacity()) {
            throw new RuntimeException("Requested capacity exceeds room type capacity");
        }

        if (room.getAvailabilityStatus() == 0) {
            throw new RuntimeException("Room with ID " + dto.getRoomId() + " is not available");
        }

        int price = roomType.getPrice();
        LocalDateTime checkIn = dto.getCheckIn().atTime(14, 0);
        LocalDateTime checkOut = dto.getCheckOut().atTime(12, 0);

        int extraPay = 0;
        int totalDays = (int) java.time.Duration.between(checkIn, checkOut).toDays() + 1;

        if (dto.getBreakfast() == true) {
            extraPay += 50000*totalDays;
        }

        AccommodationBooking accommodationBooking = AccommodationBooking.builder()
                .bookingId(generateBookingId(dto.getRoomId(), LocalDateTime.now()))
                .checkInDate(checkIn)
                .checkOutDate(checkOut)
                .status(1)
                .customerId(dto.getCustomerId())
                .customerName(dto.getCustomerName())
                .customerEmail(dto.getCustomerEmail())
                .customerPhone(dto.getCustomerPhone())
                .isBreakfast(dto.getBreakfast())
                .refund(0)
                .capacity(dto.getCapacity())
                .room(roomRepository.findById(dto.getRoomId())
                        .orElseThrow(() -> new RuntimeException("Room with ID " + dto.getRoomId() + " not found")))
                .createdDate(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .extraPay(extraPay)
                .totalDays(totalDays)
                .totalPrice(totalDays * price + extraPay)
                .build();
        room.setAvailabilityStatus(0);
        accommodationBookingRepository.save(accommodationBooking);

        return convertToDto(accommodationBooking);
    }

    @Override
    public CreateAccommodationBookingDetailDTO getRoomDetail(String roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room with ID " + roomId + " not found"));

        return CreateAccommodationBookingDetailDTO.builder()
                .roomId(room.getRoomId())
                .propertyId(room.getRoomType().getProperty().getPropertyId())
                .roomTypeId(room.getRoomType().getRoomTypeId())
                .roomName(room.getName())
                .build();
    }

    public String generateBookingId(String roomId, LocalDateTime createdDate) {
        String roomPart1 = roomId.split("-")[2];
        String roomPart2 = roomId.split("-")[3];
        String datePart = createdDate.getYear() + "-" + String.format("%02d", createdDate.getMonthValue()) + "-" + String.format("%02d", createdDate.getDayOfMonth()) +
                "-" + String.format("%02d", createdDate.getHour()) + ":" + String.format("%02d", createdDate.getMinute()) + ":" + String.format("%02d", createdDate.getSecond());

        String result = "BOOK-" + roomPart1 + "-"  + roomPart2 + "-" + datePart;

        return result;
    }

    @Override
    public AccommodationBookingDetailResponseDTO updateAccommodationBooking(UpdateAccommodationBookingRequestDTO dto) {
        AccommodationBooking accommodationBooking = accommodationBookingRepository.findById(dto.getBookingId()).get();

        if (accommodationBooking == null) {
            throw new RuntimeException("Accommodation Booking with ID " + dto.getBookingId() + " not found");
        }

        if (accommodationBooking.getRefund() != 0 || accommodationBooking.getExtraPay() != 0) {
            throw new RuntimeException("Accommodation Booking with ID " + dto.getBookingId() + " cannot be updated because it has refund or extra pay");
        }
        
        RoomType roomType = roomTypeRepository.findById(dto.getRoomTypeId()).get();
        Room newRoom = roomRepository.findById(dto.getRoomId()).get();

        if (newRoom.getAvailabilityStatus() == 0) {
            throw new RuntimeException("Room with ID " + dto.getRoomId() + " is not available");
        }

        if (dto.getCheckIn().isAfter(dto.getCheckOut()) || dto.getCheckIn().isEqual(dto.getCheckOut())) {
            throw new RuntimeException("Check-in date must be before check-out date");
        }

        if (dto.getCapacity() > roomType.getCapacity()) {
            throw new RuntimeException("Requested capacity exceeds room type capacity");
        }

        Room oldRoom = roomRepository.findById(accommodationBooking.getRoom().getRoomId()).get();
        oldRoom.setAvailabilityStatus(1);
        roomRepository.save(oldRoom);

        newRoom.setAvailabilityStatus(0);
        roomRepository.save(newRoom);

        int price = roomType.getPrice();
        LocalDateTime checkIn = dto.getCheckIn().atTime(14, 0);
        LocalDateTime checkOut = dto.getCheckOut().atTime(12, 0);

        int extraPay = 0;
        int totalDays = (int) java.time.Duration.between(checkIn, checkOut).toDays() + 1;

        if (dto.getBreakfast() == true) {
            extraPay += 50000*totalDays;
        }

        accommodationBooking.setBookingId(dto.getBookingId());
        accommodationBooking.setCheckInDate(checkIn);
        accommodationBooking.setCheckOutDate(checkOut);
        accommodationBooking.setStatus(1);
        accommodationBooking.setCustomerId(dto.getCustomerId());
        accommodationBooking.setCustomerName(dto.getCustomerName());
        accommodationBooking.setCustomerEmail(dto.getCustomerEmail());
        accommodationBooking.setCustomerPhone(dto.getCustomerPhone());
        accommodationBooking.setBreakfast(dto.getBreakfast());
        accommodationBooking.setRefund(0);
        accommodationBooking.setCapacity(dto.getCapacity());
        accommodationBooking.setRoom(newRoom);
        accommodationBooking.setUpdatedAt(LocalDateTime.now());
        accommodationBooking.setExtraPay(extraPay);
        accommodationBooking.setTotalDays(totalDays);
        accommodationBooking.setTotalPrice(totalDays * price + extraPay);

        accommodationBookingRepository.save(accommodationBooking);

        return convertToDetailDto(accommodationBooking);
    }
}
