package apap.ti._5.accomodation_2306222771_be.restservice;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.room.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.room.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RoomRestServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private RoomRestServiceImpl roomRestService;

    private Room testRoom;
    private RoomType testRoomType;
    private Property testProperty;
    private AccommodationBooking testBooking;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        testProperty = Property.builder()
                .propertyId("HOT-ABC123-001")
                .propertyName("Test Hotel")
                .type(1)
                .address("Test Address")
                .province(31)
                .description("Test Description")
                .totalRoom(5)
                .activeStatus(1)
                .income(0)
                .ownerName("Test Owner")
                .ownerId(UUID.randomUUID())
                .createdDate(LocalDateTime.now().minusDays(30))
                .updatedDate(LocalDateTime.now().minusDays(30))
                .listRoomType(new ArrayList<>())
                .build();

        testRoomType = RoomType.builder()
                .roomTypeId("001-Deluxe-1")
                .name("Deluxe")
                .price(500000)
                .description("Deluxe Room Description")
                .capacity(2)
                .facility("AC, TV, WiFi")
                .floor(1)
                .property(testProperty)
                .listRoom(new ArrayList<>())
                .createdDate(LocalDateTime.now().minusDays(30))
                .updatedDate(LocalDateTime.now().minusDays(30))
                .build();

        testRoom = Room.builder()
                .roomId("HOT-ABC123-001-101")
                .name("101")
                .availabilityStatus(1)
                .activeRoom(1)
                .maintenanceStart(LocalDateTime.now().minusDays(1))
                .maintenanceEnd(LocalDateTime.now().minusDays(1))
                .roomType(testRoomType)
                .listAccommodationBooking(new ArrayList<>())
                .createdDate(LocalDateTime.now().minusDays(30))
                .updatedDate(LocalDateTime.now().minusDays(30))
                .build();

        testBooking = AccommodationBooking.builder()
                .bookingId("BOOK-001")
                .checkInDate(LocalDateTime.now().plusDays(5))
                .checkOutDate(LocalDateTime.now().plusDays(7))
                .totalDays(2)
                .totalPrice(1000000)
                .status(1) // Paid
                .customerId(UUID.randomUUID())
                .customerName("John Doe")
                .customerEmail("john@test.com")
                .customerPhone("1234567890")
                .isBreakfast(true)
                .refund(0)
                .extraPay(0)
                .capacity(2)
                .room(testRoom)
                .createdDate(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testCreateRoomMaintenance_Success() {
        CreateRoomMaintenanceDTO dto = CreateRoomMaintenanceDTO.builder()
                .roomId("HOT-ABC123-001-101")
                .maintenanceStart(LocalDateTime.now().plusDays(1))
                .maintenanceEnd(LocalDateTime.now().plusDays(2))
                .build();

        when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));
        when(roomRepository.save(any(Room.class))).thenReturn(testRoom);

        RoomMaintenanceResponseDTO result = roomRestService.createRoomMaintenance(dto);

        assertNotNull(result);
        assertEquals("HOT-ABC123-001-101", result.getRoomId());
        assertEquals(dto.getMaintenanceStart(), result.getMaintenanceStart());
        assertEquals(dto.getMaintenanceEnd(), result.getMaintenanceEnd());
        
        verify(roomRepository).findById("HOT-ABC123-001-101");
        verify(roomRepository).save(any(Room.class));
    }

    @Test
    void testCreateRoomMaintenance_RoomNotFound() {
        CreateRoomMaintenanceDTO dto = CreateRoomMaintenanceDTO.builder()
                .roomId("NONEXISTENT-ROOM")
                .maintenanceStart(LocalDateTime.now().plusDays(1))
                .maintenanceEnd(LocalDateTime.now().plusDays(2))
                .build();

        when(roomRepository.findById("NONEXISTENT-ROOM")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> 
            roomRestService.createRoomMaintenance(dto));
        
        verify(roomRepository).findById("NONEXISTENT-ROOM");
        verify(roomRepository, never()).save(any());
    }

    @Test
    void testCreateRoomMaintenance_InvalidMaintenanceDate() {
        CreateRoomMaintenanceDTO dto = CreateRoomMaintenanceDTO.builder()
                .roomId("HOT-ABC123-001-101")
                .maintenanceStart(LocalDateTime.now().plusDays(2))
                .maintenanceEnd(LocalDateTime.now().plusDays(1)) // End before start
                .build();

        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            roomRestService.createRoomMaintenance(dto));
        
        assertEquals("Maintenance start date must be before end date", exception.getMessage());
        
        verify(roomRepository, never()).findById(any());
        verify(roomRepository, never()).save(any());
    }

    @Test
    void testCreateRoomMaintenance_ConflictWithBooking() {
        testRoom.getListAccommodationBooking().add(testBooking);

        CreateRoomMaintenanceDTO dto = CreateRoomMaintenanceDTO.builder()
                .roomId("HOT-ABC123-001-101")
                .maintenanceStart(LocalDateTime.now().plusDays(4)) // Overlaps with booking (day 5-7)
                .maintenanceEnd(LocalDateTime.now().plusDays(6))
                .build();

        when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            roomRestService.createRoomMaintenance(dto));
        
        assertEquals("Cannot schedule maintenance during active bookings", exception.getMessage());
        
        verify(roomRepository).findById("HOT-ABC123-001-101");
        verify(roomRepository, never()).save(any());
    }

    @Test
    void testCreateRoomMaintenance_MaintenanceBeforeCreatedDate() {
        testRoom.setCreatedDate(LocalDateTime.now().plusDays(5)); // Created in future

        CreateRoomMaintenanceDTO dto = CreateRoomMaintenanceDTO.builder()
                .roomId("HOT-ABC123-001-101")
                .maintenanceStart(LocalDateTime.now().plusDays(1)) // Before room created
                .maintenanceEnd(LocalDateTime.now().plusDays(2))
                .build();

        when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            roomRestService.createRoomMaintenance(dto));
        
        assertEquals("Maintenance start date must be before created date", exception.getMessage());
        
        verify(roomRepository).findById("HOT-ABC123-001-101");
        verify(roomRepository, never()).save(any());
    }

    @Test
    void testCreateRoomMaintenance_MaintenanceInPast() {
        CreateRoomMaintenanceDTO dto = CreateRoomMaintenanceDTO.builder()
                .roomId("HOT-ABC123-001-101")
                .maintenanceStart(LocalDateTime.now().minusDays(1)) // Past date
                .maintenanceEnd(LocalDateTime.now().plusDays(1))
                .build();

        when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            roomRestService.createRoomMaintenance(dto));
        
        assertEquals("Maintenance start date must be in the future", exception.getMessage());
        
        verify(roomRepository).findById("HOT-ABC123-001-101");
        verify(roomRepository, never()).save(any());
    }

    @Test
    void testCreateRoomMaintenance_NoBookingConflict() {
        // Add booking that doesn't conflict
        AccommodationBooking nonConflictingBooking = AccommodationBooking.builder()
                .bookingId("BOOK-002")
                .checkInDate(LocalDateTime.now().plusDays(10))
                .checkOutDate(LocalDateTime.now().plusDays(12))
                .status(1)
                .room(testRoom)
                .build();
        
        testRoom.getListAccommodationBooking().add(nonConflictingBooking);

        CreateRoomMaintenanceDTO dto = CreateRoomMaintenanceDTO.builder()
                .roomId("HOT-ABC123-001-101")
                .maintenanceStart(LocalDateTime.now().plusDays(1)) // No conflict
                .maintenanceEnd(LocalDateTime.now().plusDays(2))
                .build();

        when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));
        when(roomRepository.save(any(Room.class))).thenReturn(testRoom);

        RoomMaintenanceResponseDTO result = roomRestService.createRoomMaintenance(dto);

        assertNotNull(result);
        assertEquals("HOT-ABC123-001-101", result.getRoomId());
        
        verify(roomRepository).findById("HOT-ABC123-001-101");
        verify(roomRepository).save(any(Room.class));
    }

    @Test
    void testCreateRoomMaintenance_MultipleBookingsNoConflict() {
        // Add multiple bookings that don't conflict
        AccommodationBooking booking1 = AccommodationBooking.builder()
                .bookingId("BOOK-001")
                .checkInDate(LocalDateTime.now().plusDays(5))
                .checkOutDate(LocalDateTime.now().plusDays(7))
                .status(1)
                .room(testRoom)
                .build();

        AccommodationBooking booking2 = AccommodationBooking.builder()
                .bookingId("BOOK-002")
                .checkInDate(LocalDateTime.now().plusDays(10))
                .checkOutDate(LocalDateTime.now().plusDays(12))
                .status(1)
                .room(testRoom)
                .build();
        
        testRoom.getListAccommodationBooking().addAll(Arrays.asList(booking1, booking2));

        CreateRoomMaintenanceDTO dto = CreateRoomMaintenanceDTO.builder()
                .roomId("HOT-ABC123-001-101")
                .maintenanceStart(LocalDateTime.now().plusDays(1)) // Between now and first booking
                .maintenanceEnd(LocalDateTime.now().plusDays(2))
                .build();

        when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));
        when(roomRepository.save(any(Room.class))).thenReturn(testRoom);

        RoomMaintenanceResponseDTO result = roomRestService.createRoomMaintenance(dto);

        assertNotNull(result);
        assertEquals("HOT-ABC123-001-101", result.getRoomId());
        
        verify(roomRepository).findById("HOT-ABC123-001-101");
        verify(roomRepository).save(any(Room.class));
    }

    @Test
    void testCreateRoomMaintenance_ConflictWithMultipleBookings() {
        // Add booking that conflicts with maintenance
        AccommodationBooking conflictingBooking = AccommodationBooking.builder()
                .bookingId("BOOK-001")
                .checkInDate(LocalDateTime.now().plusDays(2))
                .checkOutDate(LocalDateTime.now().plusDays(4))
                .status(1)
                .room(testRoom)
                .build();
        
        testRoom.getListAccommodationBooking().add(conflictingBooking);

        CreateRoomMaintenanceDTO dto = CreateRoomMaintenanceDTO.builder()
                .roomId("HOT-ABC123-001-101")
                .maintenanceStart(LocalDateTime.now().plusDays(1)) // Overlaps with booking
                .maintenanceEnd(LocalDateTime.now().plusDays(3))
                .build();

        when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            roomRestService.createRoomMaintenance(dto));
        
        assertEquals("Cannot schedule maintenance during active bookings", exception.getMessage());
        
        verify(roomRepository).findById("HOT-ABC123-001-101");
        verify(roomRepository, never()).save(any());
    }

    @Test
    void testMaintenanceDateChecker_ValidDates() {
        LocalDateTime startDate = LocalDateTime.now().plusDays(1);
        LocalDateTime endDate = LocalDateTime.now().plusDays(2);

        boolean result = roomRestService.maintenanceDateChecker(startDate, endDate);

        assertTrue(result);
    }

    @Test
    void testMaintenanceDateChecker_InvalidDates() {
        LocalDateTime startDate = LocalDateTime.now().plusDays(2);
        LocalDateTime endDate = LocalDateTime.now().plusDays(1);

        boolean result = roomRestService.maintenanceDateChecker(startDate, endDate);

        assertFalse(result);
    }

    @Test
    void testMaintenanceDateChecker_SameDates() {
        LocalDateTime sameDate = LocalDateTime.now().plusDays(1);

        boolean result = roomRestService.maintenanceDateChecker(sameDate, sameDate);

        assertFalse(result);
    }

    @Test
    void testMaintenanceStartDateChecker_ValidDates() {
        LocalDateTime startDate = LocalDateTime.now().plusDays(1);
        LocalDateTime createdDate = LocalDateTime.now().minusDays(1);

        boolean result = roomRestService.maintenanceStartDateChecker(startDate, createdDate);

        assertTrue(result);
    }

    @Test
    void testMaintenanceStartDateChecker_InvalidDates() {
        LocalDateTime startDate = LocalDateTime.now().minusDays(1);
        LocalDateTime createdDate = LocalDateTime.now().plusDays(1);

        boolean result = roomRestService.maintenanceStartDateChecker(startDate, createdDate);

        assertFalse(result);
    }

    @Test
    void testMaintenanceStartDateChecker_SameDates() {
        LocalDateTime sameDate = LocalDateTime.now();

        boolean result = roomRestService.maintenanceStartDateChecker(sameDate, sameDate);

        assertFalse(result);
    }
}
