package apap.ti._5.accomodation_2306222771_be.restservice;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.accommodationbooking.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.accomodationbooking.*;
import apap.ti._5.accomodation_2306222771_be.security.jwt.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("AccommodationBookingRestService Unit Tests")
class AccommodationBookingRestServiceTest {

    @Mock
    private AccommodationBookingRepository accommodationBookingRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private RoomTypeRepository roomTypeRepository;

    @InjectMocks
    private AccommodationBookingRestServiceImpl accommodationBookingRestService;

    private AccommodationBooking testBooking;
    private Room testRoom;
    private RoomType testRoomType;
    private Property testProperty;
    private UUID testCustomerId;
    private UUID testOwnerId;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        testCustomerId = UUID.randomUUID();
        testOwnerId = UUID.randomUUID();

        testProperty = Property.builder()
                .propertyId("HOT-ABC123-001")
                .propertyName("Test Hotel")
                .type(1)
                .address("Test Address")
                .province(31)
                .activeStatus(1)
                .income(0)
                .ownerId(testOwnerId)
                .build();

        testRoomType = RoomType.builder()
                .roomTypeId("001-Deluxe-1")
                .name("Deluxe Room")
                .price(500000)
                .capacity(2)
                .facility("AC, TV")
                .floor(1)
                .property(testProperty)
                .build();

        testRoom = Room.builder()
                .roomId("HOT-ABC123-001-101")
                .name("101")
                .availabilityStatus(1)
                .activeRoom(1)
                .maintenanceStart(LocalDateTime.now().minusDays(5))
                .maintenanceEnd(LocalDateTime.now().minusDays(4))
                .roomType(testRoomType)
                .listAccommodationBooking(new ArrayList<>())
                .build();

        testBooking = AccommodationBooking.builder()
                .bookingId("BOOK-001")
                .checkInDate(LocalDateTime.now().plusDays(2).withHour(14).withMinute(0).withSecond(0))
                .checkOutDate(LocalDateTime.now().plusDays(4).withHour(12).withMinute(0).withSecond(0))
                .totalDays(2)
                .totalPrice(1100000) // 500000 * 2 days + 100000 breakfast
                .status(0)
                .customerId(testCustomerId)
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

    // ========== GET ALL ACCOMMODATION BOOKING ==========

    @Test
    @DisplayName("✅ Get All Bookings - Super Admin")
    void testGetAllAccommodationBooking_SuperAdmin() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);
            
            List<AccommodationBooking> bookings = new ArrayList<>();
            bookings.add(testBooking);
            when(accommodationBookingRepository.findAll()).thenReturn(bookings);

            List<AccommodationBookingResponseDTO> result = accommodationBookingRestService.getAllAccommodationBooking();

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("BOOK-001", result.get(0).getBookingId());
            assertEquals("Test Hotel", result.get(0).getPropertyName());
            assertEquals("101", result.get(0).getRoomName());
            assertEquals(0, result.get(0).getStatus());
            verify(accommodationBookingRepository).findAll();
        }
    }

    @Test
    @DisplayName("✅ Get All Bookings - Accommodation Owner")
    void testGetAllAccommodationBooking_Owner() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(testOwnerId);
            
            List<AccommodationBooking> bookings = new ArrayList<>();
            bookings.add(testBooking);
            when(accommodationBookingRepository.findByPropertyOwnerId(testOwnerId)).thenReturn(bookings);

            List<AccommodationBookingResponseDTO> result = accommodationBookingRestService.getAllAccommodationBooking();

            assertNotNull(result);
            assertEquals(1, result.size());
            verify(accommodationBookingRepository).findByPropertyOwnerId(testOwnerId);
        }
    }

    @Test
    @DisplayName("✅ Get All Bookings - Customer")
    void testGetAllAccommodationBooking_Customer() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(testCustomerId);
            
            List<AccommodationBooking> bookings = new ArrayList<>();
            bookings.add(testBooking);
            when(accommodationBookingRepository.findByCustomerIdOrderByCreatedDateDesc(testCustomerId))
                    .thenReturn(bookings);

            List<AccommodationBookingResponseDTO> result = accommodationBookingRestService.getAllAccommodationBooking();

            assertNotNull(result);
            assertEquals(1, result.size());
            verify(accommodationBookingRepository).findByCustomerIdOrderByCreatedDateDesc(testCustomerId);
        }
    }

    @Test
    @DisplayName("❌ Get All Bookings - Empty Result")
    void testGetAllAccommodationBooking_Empty() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);
            when(accommodationBookingRepository.findAll()).thenReturn(new ArrayList<>());

            List<AccommodationBookingResponseDTO> result = accommodationBookingRestService.getAllAccommodationBooking();

            assertNull(result);
        }
    }

    // ========== CREATE BOOKING ==========

    @Test
    @DisplayName("✅ Create Booking - With Breakfast")
    void testCreateBooking_WithBreakfast() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            
            CreateAccommodationBookingRequestDTO dto = CreateAccommodationBookingRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypeId("001-Deluxe-1")
                    .roomId("HOT-ABC123-001-101")
                    .roomName("101")
                    .checkIn(LocalDate.now().plusDays(2))
                    .checkOut(LocalDate.now().plusDays(4))
                    .customerId(testCustomerId)
                    .customerName("John Doe")
                    .customerEmail("john@test.com")
                    .customerPhone("1234567890")
                    .breakfast(true)
                    .capacity(2)
                    .build();

            when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
            when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));
            when(accommodationBookingRepository.save(any(AccommodationBooking.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            AccommodationBookingResponseDTO result = accommodationBookingRestService.createBooking(dto);

            assertNotNull(result);
            assertNotNull(result.getBookingId());
            assertFalse(result.getBookingId().isEmpty());
            assertEquals("Test Hotel", result.getPropertyName());
            assertEquals("101", result.getRoomName());
            assertEquals(0, result.getStatus()); // Waiting payment
            assertEquals(1100000, result.getTotalPrice()); // 500000 * 2 + 100000 breakfast
            
            verify(roomTypeRepository).findById("001-Deluxe-1");
            verify(roomRepository).findById("HOT-ABC123-001-101");
            verify(accommodationBookingRepository).save(any(AccommodationBooking.class));
        }
    }

    @Test
    @DisplayName("✅ Create Booking - Without Breakfast")
    void testCreateBooking_WithoutBreakfast() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            
            CreateAccommodationBookingRequestDTO dto = CreateAccommodationBookingRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypeId("001-Deluxe-1")
                    .roomId("HOT-ABC123-001-101")
                    .roomName("101")
                    .checkIn(LocalDate.now().plusDays(2))
                    .checkOut(LocalDate.now().plusDays(4))
                    .customerId(testCustomerId)
                    .customerName("John Doe")
                    .customerEmail("john@test.com")
                    .customerPhone("1234567890")
                    .breakfast(false)
                    .capacity(2)
                    .build();

            when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
            when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));
            when(accommodationBookingRepository.save(any(AccommodationBooking.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            AccommodationBookingResponseDTO result = accommodationBookingRestService.createBooking(dto);

            assertNotNull(result);
            assertNotNull(result.getBookingId());
            assertEquals(1000000, result.getTotalPrice()); // 500000 * 2 (no breakfast)
            
            verify(accommodationBookingRepository).save(any(AccommodationBooking.class));
        }
    }

    @Test
    @DisplayName("❌ Create Booking - Not a Customer")
    void testCreateBooking_NotCustomer() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(false);
            
            CreateAccommodationBookingRequestDTO dto = CreateAccommodationBookingRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypeId("001-Deluxe-1")
                    .roomId("HOT-ABC123-001-101")
                    .roomName("101")
                    .checkIn(LocalDate.now().plusDays(2))
                    .checkOut(LocalDate.now().plusDays(4))
                    .customerId(testCustomerId)
                    .customerName("John Doe")
                    .customerEmail("john@test.com")
                    .customerPhone("1234567890")
                    .breakfast(true)
                    .capacity(2)
                    .build();

            RuntimeException exception = assertThrows(RuntimeException.class, 
                () -> accommodationBookingRestService.createBooking(dto));
            
            assertTrue(exception.getMessage().contains("not a customer"));
        }
    }

    @Test
    @DisplayName("❌ Create Booking - Room Type Not Found")
    void testCreateBooking_RoomTypeNotFound() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            
            CreateAccommodationBookingRequestDTO dto = CreateAccommodationBookingRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypeId("INVALID-TYPE")
                    .roomId("HOT-ABC123-001-101")
                    .roomName("101")
                    .checkIn(LocalDate.now().plusDays(2))
                    .checkOut(LocalDate.now().plusDays(4))
                    .customerId(testCustomerId)
                    .customerName("John Doe")
                    .customerEmail("john@test.com")
                    .customerPhone("1234567890")
                    .breakfast(true)
                    .capacity(2)
                    .build();

            when(roomTypeRepository.findById("INVALID-TYPE")).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> accommodationBookingRestService.createBooking(dto));
        }
    }

    @Test
    @DisplayName("❌ Create Booking - Room Not Found")
    void testCreateBooking_RoomNotFound() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            
            CreateAccommodationBookingRequestDTO dto = CreateAccommodationBookingRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypeId("001-Deluxe-1")
                    .roomId("INVALID-ROOM")
                    .roomName("101")
                    .checkIn(LocalDate.now().plusDays(2))
                    .checkOut(LocalDate.now().plusDays(4))
                    .customerId(testCustomerId)
                    .customerName("John Doe")
                    .customerEmail("john@test.com")
                    .customerPhone("1234567890")
                    .breakfast(true)
                    .capacity(2)
                    .build();

            when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
            when(roomRepository.findById("INVALID-ROOM")).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> accommodationBookingRestService.createBooking(dto));
        }
    }

    @Test
    @DisplayName("❌ Create Booking - Property Not Active")
    void testCreateBooking_PropertyNotActive() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            
            testProperty.setActiveStatus(0);
            
            CreateAccommodationBookingRequestDTO dto = CreateAccommodationBookingRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypeId("001-Deluxe-1")
                    .roomId("HOT-ABC123-001-101")
                    .roomName("101")
                    .checkIn(LocalDate.now().plusDays(2))
                    .checkOut(LocalDate.now().plusDays(4))
                    .customerId(testCustomerId)
                    .customerName("John Doe")
                    .customerEmail("john@test.com")
                    .customerPhone("1234567890")
                    .breakfast(true)
                    .capacity(2)
                    .build();

            when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
            when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));

            assertThrows(RuntimeException.class, () -> accommodationBookingRestService.createBooking(dto));
        }
    }

    @Test
    @DisplayName("❌ Create Booking - Check-in After Check-out")
    void testCreateBooking_CheckInAfterCheckOut() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            
            CreateAccommodationBookingRequestDTO dto = CreateAccommodationBookingRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypeId("001-Deluxe-1")
                    .roomId("HOT-ABC123-001-101")
                    .roomName("101")
                    .checkIn(LocalDate.now().plusDays(5))
                    .checkOut(LocalDate.now().plusDays(2))
                    .customerId(testCustomerId)
                    .customerName("John Doe")
                    .customerEmail("john@test.com")
                    .customerPhone("1234567890")
                    .breakfast(true)
                    .capacity(2)
                    .build();

            when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
            when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));

            RuntimeException exception = assertThrows(RuntimeException.class, 
                () -> accommodationBookingRestService.createBooking(dto));
            assertTrue(exception.getMessage().contains("Check-in date must be before check-out date"));
        }
    }

    @Test
    @DisplayName("❌ Create Booking - Capacity Exceeds Room Type")
    void testCreateBooking_CapacityExceedsRoomType() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            
            CreateAccommodationBookingRequestDTO dto = CreateAccommodationBookingRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypeId("001-Deluxe-1")
                    .roomId("HOT-ABC123-001-101")
                    .roomName("101")
                    .checkIn(LocalDate.now().plusDays(2))
                    .checkOut(LocalDate.now().plusDays(4))
                    .customerId(testCustomerId)
                    .customerName("John Doe")
                    .customerEmail("john@test.com")
                    .customerPhone("1234567890")
                    .breakfast(true)
                    .capacity(5) // Room only accepts 2
                    .build();

            when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
            when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));

            RuntimeException exception = assertThrows(RuntimeException.class, 
                () -> accommodationBookingRestService.createBooking(dto));
            assertTrue(exception.getMessage().contains("capacity"));
        }
    }

    @Test
    @DisplayName("❌ Create Booking - Room Not Active")
    void testCreateBooking_RoomNotActive() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            
            testRoom.setActiveRoom(0);
            
            CreateAccommodationBookingRequestDTO dto = CreateAccommodationBookingRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypeId("001-Deluxe-1")
                    .roomId("HOT-ABC123-001-101")
                    .roomName("101")
                    .checkIn(LocalDate.now().plusDays(2))
                    .checkOut(LocalDate.now().plusDays(4))
                    .customerId(testCustomerId)
                    .customerName("John Doe")
                    .customerEmail("john@test.com")
                    .customerPhone("1234567890")
                    .breakfast(true)
                    .capacity(2)
                    .build();

            when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
            when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));

            RuntimeException exception = assertThrows(RuntimeException.class, 
                () -> accommodationBookingRestService.createBooking(dto));
            assertTrue(exception.getMessage().contains("not available"));
        }
    }

    // ========== UPDATE BOOKING ==========

    @Test
    @DisplayName("✅ Update Booking - Same Room, Extended Dates")
    void testUpdateAccommodationBooking_ExtendedDates() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(testCustomerId);
            
            UpdateAccommodationBookingRequestDTO dto = UpdateAccommodationBookingRequestDTO.builder()
                    .bookingId("BOOK-001")
                    .propertyId("HOT-ABC123-001")
                    .roomTypeId("001-Deluxe-1")
                    .roomId("HOT-ABC123-001-101")
                    .roomName("101")
                    .checkIn(LocalDate.now().plusDays(2))
                    .checkOut(LocalDate.now().plusDays(5)) // Extended from 4 to 5
                    .customerId(testCustomerId)
                    .customerName("John Doe")
                    .customerEmail("john@test.com")
                    .customerPhone("1234567890")
                    .breakfast(true)
                    .capacity(2)
                    .build();

            when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
            when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
            when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));
            when(roomRepository.save(any(Room.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(accommodationBookingRepository.save(any(AccommodationBooking.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.updateAccommodationBooking(dto);

            assertNotNull(result);
            assertEquals("BOOK-001", result.getBookingId());
            assertEquals(3, result.getTotalDays()); // 3 days now
            verify(accommodationBookingRepository).save(any(AccommodationBooking.class));
        }
    }

    @Test
    @DisplayName("❌ Update Booking - Not Found")
    void testUpdateAccommodationBooking_NotFound() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(testCustomerId);
            
            UpdateAccommodationBookingRequestDTO dto = UpdateAccommodationBookingRequestDTO.builder()
                    .bookingId("INVALID-BOOK")
                    .propertyId("HOT-ABC123-001")
                    .roomTypeId("001-Deluxe-1")
                    .roomId("HOT-ABC123-001-101")
                    .roomName("101")
                    .checkIn(LocalDate.now().plusDays(2))
                    .checkOut(LocalDate.now().plusDays(4))
                    .customerId(testCustomerId)
                    .customerName("John Doe")
                    .customerEmail("john@test.com")
                    .customerPhone("1234567890")
                    .breakfast(true)
                    .capacity(2)
                    .build();

            when(accommodationBookingRepository.findByBookingId("INVALID-BOOK")).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, 
                () -> accommodationBookingRestService.updateAccommodationBooking(dto));
        }
    }

    @Test
    @DisplayName("❌ Update Booking - Not Booking Owner")
    void testUpdateAccommodationBooking_NotOwner() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(UUID.randomUUID()); // Different customer
            
            UpdateAccommodationBookingRequestDTO dto = UpdateAccommodationBookingRequestDTO.builder()
                    .bookingId("BOOK-001")
                    .propertyId("HOT-ABC123-001")
                    .roomTypeId("001-Deluxe-1")
                    .roomId("HOT-ABC123-001-101")
                    .roomName("101")
                    .checkIn(LocalDate.now().plusDays(2))
                    .checkOut(LocalDate.now().plusDays(4))
                    .customerId(testCustomerId)
                    .customerName("John Doe")
                    .customerEmail("john@test.com")
                    .customerPhone("1234567890")
                    .breakfast(true)
                    .capacity(2)
                    .build();

            when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));

            assertThrows(RuntimeException.class, 
                () -> accommodationBookingRestService.updateAccommodationBooking(dto));
        }
    }

    @Test
    @DisplayName("❌ Update Booking - Invalid Status (Not Pending)")
    void testUpdateAccommodationBooking_InvalidStatus() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(testCustomerId);
            
            testBooking.setStatus(1); // Paid, not pending
            
            UpdateAccommodationBookingRequestDTO dto = UpdateAccommodationBookingRequestDTO.builder()
                    .bookingId("BOOK-001")
                    .propertyId("HOT-ABC123-001")
                    .roomTypeId("001-Deluxe-1")
                    .roomId("HOT-ABC123-001-101")
                    .roomName("101")
                    .checkIn(LocalDate.now().plusDays(2))
                    .checkOut(LocalDate.now().plusDays(4))
                    .customerId(testCustomerId)
                    .customerName("John Doe")
                    .customerEmail("john@test.com")
                    .customerPhone("1234567890")
                    .breakfast(true)
                    .capacity(2)
                    .build();

            when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));

            RuntimeException exception = assertThrows(RuntimeException.class, 
                () -> accommodationBookingRestService.updateAccommodationBooking(dto));
            assertTrue(exception.getMessage().contains("status is not pending"));
        }
    }

    @Test
    @DisplayName("❌ Update Booking - Has Refund or Extra Pay")
    void testUpdateAccommodationBooking_HasRefundOrExtraPay() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(testCustomerId);
            
            testBooking.setRefund(50000);
            
            UpdateAccommodationBookingRequestDTO dto = UpdateAccommodationBookingRequestDTO.builder()
                    .bookingId("BOOK-001")
                    .propertyId("HOT-ABC123-001")
                    .roomTypeId("001-Deluxe-1")
                    .roomId("HOT-ABC123-001-101")
                    .roomName("101")
                    .checkIn(LocalDate.now().plusDays(2))
                    .checkOut(LocalDate.now().plusDays(4))
                    .customerId(testCustomerId)
                    .customerName("John Doe")
                    .customerEmail("john@test.com")
                    .customerPhone("1234567890")
                    .breakfast(true)
                    .capacity(2)
                    .build();

            when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));

            RuntimeException exception = assertThrows(RuntimeException.class, 
                () -> accommodationBookingRestService.updateAccommodationBooking(dto));
            assertTrue(exception.getMessage().contains("refund or extra pay"));
        }
    }

    // ========== PAYMENT & CANCELLATION ==========

    @Test
    @DisplayName("✅ Pay Booking - First Time Payment")
    void testPayAccommodationBooking_FirstPayment() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
                    .bookingAccommmodationId("BOOK-001")
                    .build();

            when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
            when(accommodationBookingRepository.save(any(AccommodationBooking.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));
            when(propertyRepository.save(any(Property.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.payAccommodationBooking(dto);

            assertNotNull(result);
            assertEquals(1, result.getBookingStatus()); // Paid
            assertEquals(0, result.getExtraPay()); // Reset extra pay
            verify(propertyRepository).save(any(Property.class)); // Income updated
        }
    }

    @Test
    @DisplayName("✅ Pay Booking - With Extra Pay")
    void testPayAccommodationBooking_WithExtraPay() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            testBooking.setExtraPay(500000);
            
            PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
                    .bookingAccommmodationId("BOOK-001")
                    .build();

            when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
            when(accommodationBookingRepository.save(any(AccommodationBooking.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));
            when(propertyRepository.save(any(Property.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.payAccommodationBooking(dto);

            assertNotNull(result);
            assertEquals(1, result.getBookingStatus());
            // Income should include only extra pay amount
            verify(propertyRepository).save(argThat(prop -> prop.getIncome() == 500000));
        }
    }

    @Test
    @DisplayName("✅ Cancel Booking - Waiting Payment")
    void testCancelAccommodationBooking_WaitingPayment() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            testBooking.setStatus(0); // Waiting payment
            
            PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
                    .bookingAccommmodationId("BOOK-001")
                    .build();

            when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
            when(roomRepository.save(any(Room.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(propertyRepository.save(any(Property.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(accommodationBookingRepository.save(any(AccommodationBooking.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.cancelAccommodationBooking(dto);

            assertNotNull(result);
            assertEquals(2, result.getBookingStatus()); // Cancelled
            verify(roomRepository).save(any(Room.class)); // Room freed
        }
    }

    @Test
    @DisplayName("✅ Cancel Booking - Paid Status")
    void testCancelAccommodationBooking_PaidStatus() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            testBooking.setStatus(1); // Paid
            testBooking.setRefund(200000);
            
            PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
                    .bookingAccommmodationId("BOOK-001")
                    .build();

            when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
            when(roomRepository.save(any(Room.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(propertyRepository.save(any(Property.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(accommodationBookingRepository.save(any(AccommodationBooking.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.cancelAccommodationBooking(dto);

            assertNotNull(result);
            assertEquals(2, result.getBookingStatus()); // Cancelled
            assertEquals(0, result.getRefund()); // Reset refund
        }
    }

    @Test
    @DisplayName("✅ Get Income Statistic - Multiple Properties")
    void testGetIncomeStatistic_MultipleProperties() {
        testBooking.setStatus(4);
        testBooking.setCheckOutDate(LocalDateTime.of(2025, 11, 30, 12, 0));
        testBooking.setTotalPrice(1000000);

        Property property2 = Property.builder()
                .propertyId("HOT-ABC123-002")
                .propertyName("Another Hotel")
                .type(2)
                .activeStatus(1)
                .build();

        AccommodationBooking booking2 = AccommodationBooking.builder()
                .bookingId("BOOK-002")
                .room(testRoom)
                .status(4)
                .checkOutDate(LocalDateTime.of(2025, 11, 25, 12, 0))
                .totalPrice(500000)
                .build();

        List<Property> properties = new ArrayList<>();
        properties.add(testProperty);
        properties.add(property2);
        List<AccommodationBooking> bookings = new ArrayList<>();
        bookings.add(testBooking);
        bookings.add(booking2);

        when(propertyRepository.findAll()).thenReturn(properties);
        when(accommodationBookingRepository.findAll()).thenReturn(bookings);

        List<StatisticResponseDTO> result = accommodationBookingRestService.getIncomeStatistic(11, 2025);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("✅ Get Income Statistic - No Completed Bookings")
    void testGetIncomeStatistic_NoCompletedBookings() {
        testBooking.setStatus(0); // Not completed
        
        List<Property> properties = new ArrayList<>();
        properties.add(testProperty);
        List<AccommodationBooking> bookings = new ArrayList<>();
        bookings.add(testBooking);

        when(propertyRepository.findAll()).thenReturn(properties);
        when(accommodationBookingRepository.findAll()).thenReturn(bookings);

        List<StatisticResponseDTO> result = accommodationBookingRestService.getIncomeStatistic(11, 2025);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(0, result.get(0).getIncome()); // No income
    }

    @Test
    @DisplayName("✅ Get Income Statistic - Different Month")
    void testGetIncomeStatistic_DifferentMonth() {
        testBooking.setStatus(4);
        testBooking.setCheckOutDate(LocalDateTime.of(2025, 12, 30, 12, 0)); // December, not November
        
        List<Property> properties = new ArrayList<>();
        properties.add(testProperty);
        List<AccommodationBooking> bookings = new ArrayList<>();
        bookings.add(testBooking);

        when(propertyRepository.findAll()).thenReturn(properties);
        when(accommodationBookingRepository.findAll()).thenReturn(bookings);

        List<StatisticResponseDTO> result = accommodationBookingRestService.getIncomeStatistic(11, 2025);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(0, result.get(0).getIncome()); // No income for November
    }

    // ========== UTILITY METHODS ==========

    @Test
    @DisplayName("✅ Get Room Detail")
    void testGetRoomDetail() {
        when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));

        CreateAccommodationBookingDetailDTO result = accommodationBookingRestService.getRoomDetail("HOT-ABC123-001-101");

        assertNotNull(result);
        assertEquals("HOT-ABC123-001-101", result.getRoomId());
        assertEquals("HOT-ABC123-001", result.getPropertyId());
        assertEquals("001-Deluxe-1", result.getRoomTypeId());
        assertEquals("101", result.getRoomName());
    }

    @Test
    @DisplayName("❌ Get Room Detail - Not Found")
    void testGetRoomDetail_NotFound() {
        when(roomRepository.findById("INVALID-ROOM")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, 
            () -> accommodationBookingRestService.getRoomDetail("INVALID-ROOM"));
    }

    @Test
    @DisplayName("✅ Get Available Properties")
    void testGetAvailableProperties() {
        List<Property> properties = new ArrayList<>();
        properties.add(testProperty);
        when(propertyRepository.findByActiveStatus(1)).thenReturn(properties);

        List<PropertyOptionDTO> result = accommodationBookingRestService.getAvailableProperties();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("HOT-ABC123-001", result.get(0).getPropertyId());
        assertEquals("Test Hotel", result.get(0).getPropertyName());
    }

    @Test
    @DisplayName("✅ Get Room Types By Property")
    void testGetRoomTypesByProperty() {
        List<RoomType> roomTypes = new ArrayList<>();
        roomTypes.add(testRoomType);
        when(roomTypeRepository.findByPropertyPropertyId("HOT-ABC123-001")).thenReturn(roomTypes);

        List<RoomTypeOptionDTO> result = accommodationBookingRestService.getRoomTypesByProperty("HOT-ABC123-001");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("001-Deluxe-1", result.get(0).getRoomTypeId());
        assertEquals("Deluxe Room", result.get(0).getName());
        assertEquals(500000, result.get(0).getPrice());
    }

    @Test
    @DisplayName("✅ Get Available Rooms - No Bookings")
    void testGetAvailableRooms_NoBookings() {
        List<Room> rooms = new ArrayList<>();
        rooms.add(testRoom);
        when(roomRepository.findByRoomTypeRoomTypeId("001-Deluxe-1")).thenReturn(rooms);
        when(accommodationBookingRepository.findByBookingId("EXCLUDE")).thenReturn(Optional.empty());

        List<RoomOptionDTO> result = accommodationBookingRestService.getAvailableRooms(
            "001-Deluxe-1", 
            LocalDate.now().plusDays(5), 
            LocalDate.now().plusDays(7), 
            "EXCLUDE"
        );

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("HOT-ABC123-001-101", result.get(0).getRoomId());
    }

    @Test
    @DisplayName("❌ Get Available Rooms - Overlapping Booking")
    void testGetAvailableRooms_OverlappingBooking() {
        AccommodationBooking overlappingBooking = AccommodationBooking.builder()
                .bookingId("BOOK-002")
                .checkInDate(LocalDateTime.now().plusDays(4).withHour(14).withMinute(0))
                .checkOutDate(LocalDateTime.now().plusDays(6).withHour(12).withMinute(0))
                .status(1) // Active
                .build();

        testRoom.setListAccommodationBooking(new ArrayList<>());
        testRoom.getListAccommodationBooking().add(overlappingBooking);

        List<Room> rooms = new ArrayList<>();
        rooms.add(testRoom);
        when(roomRepository.findByRoomTypeRoomTypeId("001-Deluxe-1")).thenReturn(rooms);
        when(accommodationBookingRepository.findByBookingId("EXCLUDE")).thenReturn(Optional.empty());

        List<RoomOptionDTO> result = accommodationBookingRestService.getAvailableRooms(
            "001-Deluxe-1", 
            LocalDate.now().plusDays(5), 
            LocalDate.now().plusDays(7), 
            "EXCLUDE"
        );

        assertNotNull(result);
        assertEquals(0, result.size()); // Room not available due to overlap
    }

    @Test
    @DisplayName("✅ Get Property From Room")
    void testGetPropertyFromRoom() {
        Property result = accommodationBookingRestService.getPropertyFromRoom(testRoom);

        assertNotNull(result);
        assertEquals("HOT-ABC123-001", result.getPropertyId());
        assertEquals("Test Hotel", result.getPropertyName());
    }

    @Test
    @DisplayName("✅ Convert To DTO")
    void testConvertToDto() {
        AccommodationBookingResponseDTO result = accommodationBookingRestService.convertToDto(testBooking);

        assertNotNull(result);
        assertEquals("BOOK-001", result.getBookingId());
        assertEquals("Test Hotel", result.getPropertyName());
        assertEquals("101", result.getRoomName());
        assertEquals(0, result.getStatus());
        assertEquals(1100000, result.getTotalPrice());
    }

    @Test
    @DisplayName("✅ Convert To DTO - Null Input")
    void testConvertToDto_Null() {
        AccommodationBookingResponseDTO result = accommodationBookingRestService.convertToDto(null);

        assertNull(result);
    }

    @Test
    @DisplayName("✅ Total Accommodation Booking")
    void testTotalAccommodationBooking() {
        AccommodationBooking booking2 = AccommodationBooking.builder()
                .bookingId("BOOK-002")
                .room(testRoom)
                .status(1)
                .build();

        List<AccommodationBooking> bookings = new ArrayList<>();
        bookings.add(testBooking);
        bookings.add(booking2);
        when(accommodationBookingRepository.findAll()).thenReturn(bookings);

        int result = accommodationBookingRestService.totalAccommodationBooking();

        assertEquals(2, result);
    }

    @Test
    @DisplayName("✅ Total Accommodation Booking - Null List")
    void testTotalAccommodationBooking_Null() {
        when(accommodationBookingRepository.findAll()).thenReturn(null);

        int result = accommodationBookingRestService.totalAccommodationBooking();

        assertEquals(0, result);
    }

    // ========== SEARCH & FILTER TESTS ==========

    @Test
    @DisplayName("✅ Get Accommodation Booking By Search")
    void testGetAccommodationBookingBySearch() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);
            
            List<AccommodationBooking> bookings = new ArrayList<>();
            bookings.add(testBooking);
            when(accommodationBookingRepository.findBookingBySearch("BOOK-001")).thenReturn(bookings);

            List<AccommodationBookingResponseDTO> result = accommodationBookingRestService.getAccommodationBookingBySearch("BOOK-001");

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("BOOK-001", result.get(0).getBookingId());
        }
    }

    @Test
    @DisplayName("✅ Get Accommodation Booking By Search - As Owner")
    void testGetAccommodationBookingBySearch_AsOwner() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(testOwnerId);
            
            List<AccommodationBooking> bookings = new ArrayList<>();
            bookings.add(testBooking);
            when(accommodationBookingRepository.findBookingBySearch("BOOK-001")).thenReturn(bookings);
            when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));

            List<AccommodationBookingResponseDTO> result = accommodationBookingRestService.getAccommodationBookingBySearch("BOOK-001");

            assertNotNull(result);
            // Filter by owner ID should work
        }
    }

    @Test
    @DisplayName("✅ Get Accommodation Booking By Status")
    void testGetAccommodationBookingByStatus() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);
            
            List<AccommodationBooking> bookings = new ArrayList<>();
            bookings.add(testBooking);
            when(accommodationBookingRepository.findByStatus(0)).thenReturn(bookings);

            List<AccommodationBookingResponseDTO> result = accommodationBookingRestService.getAccommodationBookingByStatus(0);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(0, result.get(0).getStatus());
        }
    }

    @Test
    @DisplayName("✅ Get Accommodation Booking By Status - Paid")
    void testGetAccommodationBookingByStatus_Paid() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);
            
            testBooking.setStatus(1);
            List<AccommodationBooking> bookings = new ArrayList<>();
            bookings.add(testBooking);
            when(accommodationBookingRepository.findByStatus(1)).thenReturn(bookings);

            List<AccommodationBookingResponseDTO> result = accommodationBookingRestService.getAccommodationBookingByStatus(1);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(1, result.get(0).getStatus());
        }
    }

    @Test
    @DisplayName("✅ Get Accommodation Booking By Status - Cancelled")
    void testGetAccommodationBookingByStatus_Cancelled() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);
            
            testBooking.setStatus(2);
            List<AccommodationBooking> bookings = new ArrayList<>();
            bookings.add(testBooking);
            when(accommodationBookingRepository.findByStatus(2)).thenReturn(bookings);

            List<AccommodationBookingResponseDTO> result = accommodationBookingRestService.getAccommodationBookingByStatus(2);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(2, result.get(0).getStatus());
        }
    }

    @Test
    @DisplayName("✅ Get Accommodation Booking By Status And Search")
    void testGetAccommodationBookingByStatusAndSearch() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);
            
            testBooking.setStatus(0);
            List<AccommodationBooking> bookings = new ArrayList<>();
            bookings.add(testBooking);
            when(accommodationBookingRepository.findByStatusAndBookingId(0, "BOOK-001")).thenReturn(bookings);

            List<AccommodationBookingResponseDTO> result = accommodationBookingRestService.getAccommodationBookingByStatusAndSearch(0, "BOOK-001");

            assertNotNull(result);
            assertEquals(1, result.size());
        }
    }

    @Test
    @DisplayName("✅ Get Accommodation Booking Detail By ID")
    void testGetAccommodationBookingDetailByBookingId() {
        when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));

        AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.getAccommodationBookingDetailByBookingId("BOOK-001");

        assertNotNull(result);
        assertEquals("BOOK-001", result.getBookingId());
        assertEquals("Test Hotel", result.getPropertyName());
        assertEquals(2, result.getTotalDays());
        assertEquals(1100000, result.getTotalPrice());
        assertEquals(0, result.getBookingStatus());
        assertEquals("john@test.com", result.getCustomerEmail());
        assertEquals(true, result.isBreakfast());
        assertEquals(0, result.getRefund());
        assertEquals(0, result.getExtraPay());
        assertEquals(2, result.getCapacity());
    }

    @Test
    @DisplayName("❌ Get Accommodation Booking Detail - Not Found")
    void testGetAccommodationBookingDetailByBookingId_NotFound() {
        when(accommodationBookingRepository.findByBookingId("INVALID")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, 
            () -> accommodationBookingRestService.getAccommodationBookingDetailByBookingId("INVALID"));
    }

    // ========== ROOM AVAILABILITY TESTS ==========

    @Test
    @DisplayName("✅ Is Room Available - Active Room, No Bookings")
    void testIsRoomAvailable_ActiveRoomNoBookings() {
        testRoom.setActiveRoom(1);
        testRoom.setMaintenanceStart(LocalDateTime.now().minusDays(10));
        testRoom.setMaintenanceEnd(LocalDateTime.now().minusDays(9));
        testRoom.setListAccommodationBooking(new ArrayList<>());

        List<Room> rooms = new ArrayList<>();
        rooms.add(testRoom);
        when(roomRepository.findByRoomTypeRoomTypeId("001-Deluxe-1")).thenReturn(rooms);
        when(accommodationBookingRepository.findByBookingId("EXCLUDE")).thenReturn(Optional.empty());

        List<RoomOptionDTO> result = accommodationBookingRestService.getAvailableRooms(
            "001-Deluxe-1",
            LocalDate.now().plusDays(5),
            LocalDate.now().plusDays(7),
            "EXCLUDE"
        );

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("❌ Is Room Available - Inactive Room")
    void testIsRoomAvailable_InactiveRoom() {
        testRoom.setActiveRoom(0);
        testRoom.setListAccommodationBooking(new ArrayList<>());

        List<Room> rooms = new ArrayList<>();
        rooms.add(testRoom);
        when(roomRepository.findByRoomTypeRoomTypeId("001-Deluxe-1")).thenReturn(rooms);
        when(accommodationBookingRepository.findByBookingId("EXCLUDE")).thenReturn(Optional.empty());

        List<RoomOptionDTO> result = accommodationBookingRestService.getAvailableRooms(
            "001-Deluxe-1",
            LocalDate.now().plusDays(5),
            LocalDate.now().plusDays(7),
            "EXCLUDE"
        );

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    @DisplayName("❌ Is Room Available - During Maintenance Period")
    void testIsRoomAvailable_DuringMaintenance() {
        LocalDate today = LocalDate.now();
        testRoom.setActiveRoom(1);
        testRoom.setMaintenanceStart(today.plusDays(4).atTime(0, 0));
        testRoom.setMaintenanceEnd(today.plusDays(8).atTime(23, 59));
        testRoom.setListAccommodationBooking(new ArrayList<>());

        List<Room> rooms = new ArrayList<>();
        rooms.add(testRoom);
        when(roomRepository.findByRoomTypeRoomTypeId("001-Deluxe-1")).thenReturn(rooms);
        when(accommodationBookingRepository.findByBookingId("EXCLUDE")).thenReturn(Optional.empty());

        List<RoomOptionDTO> result = accommodationBookingRestService.getAvailableRooms(
            "001-Deluxe-1",
            today.plusDays(5),
            today.plusDays(7),
            "EXCLUDE"
        );

        assertNotNull(result);
        assertEquals(0, result.size()); // Room under maintenance
    }

    @Test
    @DisplayName("❌ Is Room Available - Has Cancelled Booking")
    void testIsRoomAvailable_CancelledBooking() {
        AccommodationBooking cancelledBooking = AccommodationBooking.builder()
                .bookingId("BOOK-CANCELLED")
                .checkInDate(LocalDateTime.now().plusDays(5).withHour(14).withMinute(0))
                .checkOutDate(LocalDateTime.now().plusDays(7).withHour(12).withMinute(0))
                .status(2) // Cancelled
                .build();

        testRoom.setActiveRoom(1);
        testRoom.setMaintenanceStart(LocalDateTime.now().minusDays(10));
        testRoom.setMaintenanceEnd(LocalDateTime.now().minusDays(9));
        testRoom.setListAccommodationBooking(new ArrayList<>());
        testRoom.getListAccommodationBooking().add(cancelledBooking);

        List<Room> rooms = new ArrayList<>();
        rooms.add(testRoom);
        when(roomRepository.findByRoomTypeRoomTypeId("001-Deluxe-1")).thenReturn(rooms);
        when(accommodationBookingRepository.findByBookingId("EXCLUDE")).thenReturn(Optional.empty());

        List<RoomOptionDTO> result = accommodationBookingRestService.getAvailableRooms(
            "001-Deluxe-1",
            LocalDate.now().plusDays(5),
            LocalDate.now().plusDays(7),
            "EXCLUDE"
        );

        assertNotNull(result);
        assertEquals(1, result.size()); // Cancelled booking doesn't block room
    }

    @Test
    @DisplayName("✅ Get Available Rooms - With Exclude Booking ID")
    void testGetAvailableRooms_WithExcludeBookingId() {
        AccommodationBooking existingBooking = AccommodationBooking.builder()
                .bookingId("BOOK-EXISTING")
                .room(testRoom)
                .build();

        List<Room> rooms = new ArrayList<>();
        rooms.add(testRoom);
        when(roomRepository.findByRoomTypeRoomTypeId("001-Deluxe-1")).thenReturn(rooms);
        when(accommodationBookingRepository.findByBookingId("BOOK-EXISTING")).thenReturn(Optional.of(existingBooking));

        List<RoomOptionDTO> result = accommodationBookingRestService.getAvailableRooms(
            "001-Deluxe-1",
            LocalDate.now().plusDays(5),
            LocalDate.now().plusDays(7),
            "BOOK-EXISTING"
        );

        assertNotNull(result);
        // Should include the excluded booking's room
        assertTrue(result.size() > 0);
    }

    // ========== CHECK PAYMENT TESTS ==========

    @Test
    @DisplayName("✅ Check Payment - Waiting Payment, Future Check-In")
    void testCheckPaymentAccommodationBooking_WaitingPayment_FutureCheckIn() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            testBooking.setStatus(0);
            testBooking.setCheckInDate(LocalDateTime.now().plusDays(10));
            
            PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
                    .bookingAccommmodationId("BOOK-001")
                    .build();

            when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));

            AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.checkPaymentAccommodationBooking(dto);

            assertNotNull(result);
            assertEquals(0, result.getBookingStatus()); // Still waiting
        }
    }

    @Test
    @DisplayName("✅ Check Payment - Waiting Payment, Check-In Passed")
    void testCheckPaymentAccommodationBooking_WaitingPayment_CheckInPassed() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            testBooking.setStatus(0);
            testBooking.setCheckInDate(LocalDateTime.now().minusHours(1));
            
            PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
                    .bookingAccommmodationId("BOOK-001")
                    .build();

            when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
            when(roomRepository.save(any(Room.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(propertyRepository.save(any(Property.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(accommodationBookingRepository.save(any(AccommodationBooking.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.checkPaymentAccommodationBooking(dto);

            assertNotNull(result);
            assertEquals(2, result.getBookingStatus()); // Auto-cancelled
        }
    }

    @Test
    @DisplayName("✅ Check Payment - Paid Status")
    void testCheckPaymentAccommodationBooking_PaidStatus() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            testBooking.setStatus(1); // Paid
            
            PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
                    .bookingAccommmodationId("BOOK-001")
                    .build();

            when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));

            AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.checkPaymentAccommodationBooking(dto);

            assertNotNull(result);
            assertEquals(1, result.getBookingStatus()); // Remains paid
        }
    }

    @Test
    @DisplayName("✅ Check Payment - Cancelled Status")
    void testCheckPaymentAccommodationBooking_CancelledStatus() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            testBooking.setStatus(2); // Cancelled
            
            PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
                    .bookingAccommmodationId("BOOK-001")
                    .build();

            when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));

            AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.checkPaymentAccommodationBooking(dto);

            assertNotNull(result);
            assertEquals(2, result.getBookingStatus());
        }
    }

    @Test
    @DisplayName("❌ Check Payment - Booking Not Found")
    void testCheckPaymentAccommodationBooking_NotFound() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
                    .bookingAccommmodationId("INVALID")
                    .build();

            when(accommodationBookingRepository.findByBookingId("INVALID")).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class,
                () -> accommodationBookingRestService.checkPaymentAccommodationBooking(dto));
        }
    }

    @Test
    @DisplayName("❌ Check Payment - Invalid Status")
    void testCheckPaymentAccommodationBooking_InvalidStatus() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            testBooking.setStatus(99); // Invalid status
            
            PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
                    .bookingAccommmodationId("BOOK-001")
                    .build();

            when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));

            assertThrows(RuntimeException.class,
                () -> accommodationBookingRestService.checkPaymentAccommodationBooking(dto));
        }
    }

    // ========== CANCEL BOOKING EDGE CASES ==========

    @Test
    @DisplayName("✅ Cancel Booking - Waiting Payment With Extra Pay")
    void testCancelAccommodationBooking_WaitingPaymentWithExtraPay() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            testBooking.setStatus(0); // Waiting payment
            testBooking.setExtraPay(200000);
            
            PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
                    .bookingAccommmodationId("BOOK-001")
                    .build();

            when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
            when(roomRepository.save(any(Room.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(propertyRepository.save(any(Property.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(accommodationBookingRepository.save(any(AccommodationBooking.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.cancelAccommodationBooking(dto);

            assertNotNull(result);
            assertEquals(2, result.getBookingStatus()); // Cancelled
            assertEquals(0, result.getExtraPay()); // Reset
        }
    }

    @Test
    @DisplayName("✅ Cancel Booking - Already Cancelled")
    void testCancelAccommodationBooking_AlreadyCancelled() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            testBooking.setStatus(2); // Already cancelled
            
            PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
                    .bookingAccommmodationId("BOOK-001")
                    .build();

            when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
            when(roomRepository.save(any(Room.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(propertyRepository.save(any(Property.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(accommodationBookingRepository.save(any(AccommodationBooking.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.cancelAccommodationBooking(dto);

            assertNotNull(result);
            assertEquals(2, result.getBookingStatus());
        }
    }

    @Test
    @DisplayName("✅ Pay Booking - Not Pending Status")
    void testPayAccommodationBooking_NotPendingStatus() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            testBooking.setStatus(1); // Already paid
            
            PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
                    .bookingAccommmodationId("BOOK-001")
                    .build();

            when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));

            assertThrows(RuntimeException.class,
                () -> accommodationBookingRestService.payAccommodationBooking(dto));
        }
    }

    @Test
    @DisplayName("✅ Pay Booking - Booking Not Found")
    void testPayAccommodationBooking_NotFound() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
                    .bookingAccommmodationId("INVALID")
                    .build();

            when(accommodationBookingRepository.findByBookingId("INVALID")).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class,
                () -> accommodationBookingRestService.payAccommodationBooking(dto));
        }
    }

    @Test
    @DisplayName("❌ Cancel Booking - Booking Not Found")
    void testCancelAccommodationBooking_NotFound() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
                    .bookingAccommmodationId("INVALID")
                    .build();

            when(accommodationBookingRepository.findByBookingId("INVALID")).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class,
                () -> accommodationBookingRestService.cancelAccommodationBooking(dto));
        }
    }

    @Test
    @DisplayName("✅ Update Booking - Change Room with Booking Reference")
    void testUpdateAccommodationBooking_ChangeRoomWithBookingId() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(testCustomerId);
            
            Room newRoom = Room.builder()
                    .roomId("HOT-ABC123-001-102")
                    .name("102")
                    .availabilityStatus(1)
                    .activeRoom(1)
                    .roomType(testRoomType)
                    .listAccommodationBooking(new ArrayList<>())
                    .build();
            
            testBooking.setBookingId("BOOK-ABC-001-ABC");
            
            UpdateAccommodationBookingRequestDTO dto = UpdateAccommodationBookingRequestDTO.builder()
                    .bookingId("BOOK-ABC-001-ABC")
                    .propertyId("HOT-ABC123-001")
                    .roomTypeId("001-Deluxe-1")
                    .roomId("HOT-ABC123-001-102")
                    .roomName("102")
                    .checkIn(LocalDate.now().plusDays(2))
                    .checkOut(LocalDate.now().plusDays(4))
                    .customerId(testCustomerId)
                    .customerName("John Doe")
                    .customerEmail("john@test.com")
                    .customerPhone("1234567890")
                    .breakfast(true)
                    .capacity(2)
                    .build();

            when(accommodationBookingRepository.findByBookingId("BOOK-ABC-001-ABC")).thenReturn(Optional.of(testBooking));
            when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
            when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));
            when(roomRepository.findById("HOT-ABC123-001-102")).thenReturn(Optional.of(newRoom));
            when(roomRepository.save(any(Room.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(accommodationBookingRepository.save(any(AccommodationBooking.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.updateAccommodationBooking(dto);

            assertNotNull(result);
            // Booking ID should be updated with new room reference
            assertTrue(result.getBookingId().contains("102"));
        }
    }

    // ========== CONVERT TO DETAIL DTO TESTS ==========

    @Test
    @DisplayName("✅ Convert To Detail DTO - Full Data")
    void testConvertToDetailDto_FullData() {
        AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.convertToDetailDto(testBooking);

        assertNotNull(result);
        assertEquals("BOOK-001", result.getBookingId());
        assertEquals("Test Hotel", result.getPropertyName());
        assertEquals("101", result.getRoomName());
        assertEquals(2, result.getTotalDays());
        assertEquals(1100000, result.getTotalPrice());
        assertEquals(0, result.getBookingStatus());
        assertEquals("John Doe", result.getCustomerName());
        assertEquals("john@test.com", result.getCustomerEmail());
        assertEquals("1234567890", result.getCustomerPhone());
        assertEquals(testCustomerId, result.getCustomerId());
        assertEquals(true, result.isBreakfast());
        assertEquals(0, result.getRefund());
        assertEquals(0, result.getExtraPay());
        assertEquals(2, result.getCapacity());
        assertNotNull(result.getCreatedAt());
        assertNotNull(result.getUpdatedAt());
    }

    @Test
    @DisplayName("✅ Convert To Detail DTO - Null Input")
    void testConvertToDetailDto_Null() {
        AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.convertToDetailDto(null);

        assertNull(result);
    }

    // ========== ADDITIONAL EDGE CASES ==========

    @Test
    @DisplayName("✅ Get Available Rooms - Empty Room List")
    void testGetAvailableRooms_EmptyRoomList() {
        when(roomRepository.findByRoomTypeRoomTypeId("001-Deluxe-1")).thenReturn(new ArrayList<>());
        when(accommodationBookingRepository.findByBookingId("EXCLUDE")).thenReturn(Optional.empty());

        List<RoomOptionDTO> result = accommodationBookingRestService.getAvailableRooms(
            "001-Deluxe-1",
            LocalDate.now().plusDays(5),
            LocalDate.now().plusDays(7),
            "EXCLUDE"
        );

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    @DisplayName("✅ Create Booking - 1 Day Stay")
    void testCreateBooking_OneDayStay() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            
            CreateAccommodationBookingRequestDTO dto = CreateAccommodationBookingRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypeId("001-Deluxe-1")
                    .roomId("HOT-ABC123-001-101")
                    .roomName("101")
                    .checkIn(LocalDate.now().plusDays(2))
                    .checkOut(LocalDate.now().plusDays(3)) // 1 day
                    .customerId(testCustomerId)
                    .customerName("John Doe")
                    .customerEmail("john@test.com")
                    .customerPhone("1234567890")
                    .breakfast(true)
                    .capacity(1)
                    .build();

            when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
            when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));
            when(accommodationBookingRepository.save(any(AccommodationBooking.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            AccommodationBookingResponseDTO result = accommodationBookingRestService.createBooking(dto);

            assertNotNull(result);
            assertEquals(550000, result.getTotalPrice()); // 500000 + (50000 * 1 day)
        }
    }

    @Test
    @DisplayName("✅ Create Booking - Many Days Stay")
    void testCreateBooking_ManyDaysStay() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            
            CreateAccommodationBookingRequestDTO dto = CreateAccommodationBookingRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypeId("001-Deluxe-1")
                    .roomId("HOT-ABC123-001-101")
                    .roomName("101")
                    .checkIn(LocalDate.now().plusDays(2))
                    .checkOut(LocalDate.now().plusDays(8)) // 6 days
                    .customerId(testCustomerId)
                    .customerName("John Doe")
                    .customerEmail("john@test.com")
                    .customerPhone("1234567890")
                    .breakfast(true)
                    .capacity(2)
                    .build();

            when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
            when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));
            when(accommodationBookingRepository.save(any(AccommodationBooking.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            AccommodationBookingResponseDTO result = accommodationBookingRestService.createBooking(dto);

            assertNotNull(result);
            assertEquals(3300000, result.getTotalPrice()); // (500000 * 6) + (50000 * 6)
        }
    }
}