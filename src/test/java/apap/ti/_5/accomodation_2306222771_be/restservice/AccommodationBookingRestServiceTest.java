// package apap.ti._5.accomodation_2306222771_be.restservice;

// import apap.ti._5.accomodation_2306222771_be.model.*;
// import apap.ti._5.accomodation_2306222771_be.repository.*;
// import apap.ti._5.accomodation_2306222771_be.restdto.request.accommodationbooking.*;
// import apap.ti._5.accomodation_2306222771_be.restdto.response.accomodationbooking.*;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.MockitoAnnotations;

// import java.time.LocalDate;
// import java.time.LocalDateTime;
// import java.util.*;

// import static org.junit.jupiter.api.Assertions.*;
// import static org.mockito.ArgumentMatchers.*;
// import static org.mockito.Mockito.*;

// class AccommodationBookingRestServiceTest {

//     @Mock
//     private AccommodationBookingRepository accommodationBookingRepository;

//     @Mock
//     private RoomRepository roomRepository;

//     @Mock
//     private PropertyRepository propertyRepository;

//     @Mock
//     private RoomTypeRepository roomTypeRepository;

//     @InjectMocks
//     private AccommodationBookingRestServiceImpl accommodationBookingRestService;

//     private AccommodationBooking testBooking;
//     private Room testRoom;
//     private RoomType testRoomType;
//     private Property testProperty;

//     @BeforeEach
//     void setUp() {
//         MockitoAnnotations.openMocks(this);

//         testProperty = Property.builder()
//                 .propertyId("HOT-ABC123-001")
//                 .propertyName("Test Hotel")
//                 .type(1)
//                 .address("Test Address")
//                 .income(0)
//                 .build();

//         testRoomType = RoomType.builder()
//                 .roomTypeId("001-Deluxe-1")
//                 .name("Deluxe Room")
//                 .price(500000)
//                 .capacity(2)
//                 .facility("AC, TV")
//                 .floor(1)
//                 .property(testProperty)
//                 .build();

//         testRoom = Room.builder()
//                 .roomId("HOT-ABC123-001-101")  // Format: propertyId-roomName
//                 .name("Room 101")
//                 .availabilityStatus(1)
//                 .activeRoom(1)
//                 .maintenanceStart(LocalDateTime.now().minusDays(1))
//                 .maintenanceEnd(LocalDateTime.now().minusDays(1))
//                 .roomType(testRoomType)
//                 .listAccommodationBooking(new ArrayList<>())
//                 .build();

//         testBooking = AccommodationBooking.builder()
//                 .bookingId("BOOK-001")
//                 .checkInDate(LocalDateTime.now().plusDays(1))
//                 .checkOutDate(LocalDateTime.now().plusDays(3))
//                 .totalDays(2)
//                 .totalPrice(1000000)
//                 .status(0)
//                 .customerId(UUID.randomUUID())
//                 .customerName("John Doe")
//                 .customerEmail("john@test.com")
//                 .customerPhone("1234567890")
//                 .isBreakfast(true)
//                 .refund(0)
//                 .extraPay(0)
//                 .capacity(2)
//                 .room(testRoom)
//                 .createdDate(LocalDateTime.now())
//                 .updatedAt(LocalDateTime.now())
//                 .build();
//     }

//     @Test
//     void testGetAllAccommodationBooking() {
//         List<AccommodationBooking> bookings = Arrays.asList(testBooking);
//         when(accommodationBookingRepository.findAll()).thenReturn(bookings);

//         List<AccommodationBookingResponseDTO> result = accommodationBookingRestService.getAllAccommodationBooking();

//         assertNotNull(result);
//         assertEquals(1, result.size());
//         assertEquals("BOOK-001", result.get(0).getBookingId());
//     }

//     @Test
//     void testGetAllAccommodationBooking_Empty() {
//         when(accommodationBookingRepository.findAll()).thenReturn(new ArrayList<>());

//         List<AccommodationBookingResponseDTO> result = accommodationBookingRestService.getAllAccommodationBooking();

//         assertNull(result);
//     }

//     @Test
//     void testTotalAccommodationBooking() {
//         List<AccommodationBooking> bookings = Arrays.asList(testBooking);
//         when(accommodationBookingRepository.findAll()).thenReturn(bookings);

//         int result = accommodationBookingRestService.totalAccommodationBooking();

//         assertEquals(1, result);
//     }

//     @Test
//     void testTotalAccommodationBooking_Null() {
//         when(accommodationBookingRepository.findAll()).thenReturn(null);

//         int result = accommodationBookingRestService.totalAccommodationBooking();

//         assertEquals(0, result);
//     }

//     @Test
//     void testConvertToDto() {
//         AccommodationBookingResponseDTO result = accommodationBookingRestService.convertToDto(testBooking);

//         assertNotNull(result);
//         assertEquals("BOOK-001", result.getBookingId());
//         assertEquals("Test Hotel", result.getPropertyName());
//         assertEquals("Room 101", result.getRoomName());
//     }

//     @Test
//     void testConvertToDto_Null() {
//         AccommodationBookingResponseDTO result = accommodationBookingRestService.convertToDto(null);

//         assertNull(result);
//     }

//     @Test
//     void testGetAccommodationBookingBySearch() {
//         List<AccommodationBooking> bookings = Arrays.asList(testBooking);
//         when(accommodationBookingRepository.findBookingBySearch("BOOK-001")).thenReturn(bookings);

//         List<AccommodationBookingResponseDTO> result = accommodationBookingRestService.getAccommodationBookingBySearch("BOOK-001");

//         assertNotNull(result);
//         assertEquals(1, result.size());
//         assertEquals("BOOK-001", result.get(0).getBookingId());
//     }

//     @Test
//     void testGetAccommodationBookingByStatus() {
//         List<AccommodationBooking> bookings = Arrays.asList(testBooking);
//         when(accommodationBookingRepository.findByStatus(0)).thenReturn(bookings);

//         List<AccommodationBookingResponseDTO> result = accommodationBookingRestService.getAccommodationBookingByStatus(0);

//         assertNotNull(result);
//         assertEquals(1, result.size());
//         assertEquals("BOOK-001", result.get(0).getBookingId());
//     }

//     @Test
//     void testGetAccommodationBookingByStatusAndSearch() {
//         List<AccommodationBooking> bookings = Arrays.asList(testBooking);
//         when(accommodationBookingRepository.findByStatusAndBookingId(0, "BOOK-001")).thenReturn(bookings);

//         List<AccommodationBookingResponseDTO> result = accommodationBookingRestService.getAccommodationBookingByStatusAndSearch(0, "BOOK-001");

//         assertNotNull(result);
//         assertEquals(1, result.size());
//         assertEquals("BOOK-001", result.get(0).getBookingId());
//     }

//     @Test
//     void testGetAccommodationBookingDetailByBookingId() {
//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));

//         AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.getAccommodationBookingDetailByBookingId("BOOK-001");

//         assertNotNull(result);
//         assertEquals("BOOK-001", result.getBookingId());
//         assertEquals("John Doe", result.getCustomerName());
//     }

//     @Test
//     void testGetAccommodationBookingDetailByBookingId_NotFound() {
//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.empty());

//         assertThrows(RuntimeException.class, () -> 
//             accommodationBookingRestService.getAccommodationBookingDetailByBookingId("BOOK-001"));
//     }

//     @Test
//     void testGetAvailableProperties() {
//         testProperty.setActiveStatus(1);
        
//         List<Property> properties = Arrays.asList(testProperty);
        
//         when(propertyRepository.findByActiveStatus(1)).thenReturn(properties);

//         List<PropertyOptionDTO> result = accommodationBookingRestService.getAvailableProperties();

//         assertNotNull(result);
//         assertEquals(1, result.size());
//         assertEquals("HOT-ABC123-001", result.get(0).getPropertyId());
//         assertEquals("Test Hotel", result.get(0).getPropertyName());
        
//         verify(propertyRepository).findByActiveStatus(1);
//     }

//     @Test
//     void testGetRoomTypesByProperty() {
//         List<RoomType> roomTypes = Arrays.asList(testRoomType);
//         when(roomTypeRepository.findByPropertyPropertyId("HOT-ABC123-001")).thenReturn(roomTypes);

//         List<RoomTypeOptionDTO> result = accommodationBookingRestService.getRoomTypesByProperty("HOT-ABC123-001");

//         assertNotNull(result);
//         assertEquals(1, result.size());
//         assertEquals("001-Deluxe-1", result.get(0).getRoomTypeId());
//     }

//     @Test
//     void testGetAvailableRooms() {
//         List<Room> rooms = Arrays.asList(testRoom);
//         when(roomRepository.findByRoomTypeRoomTypeId("001-Deluxe-1")).thenReturn(rooms);
//         when(accommodationBookingRepository.findByBookingId("EXCLUDE-001")).thenReturn(Optional.empty());

//         List<RoomOptionDTO> result = accommodationBookingRestService.getAvailableRooms(
//             "001-Deluxe-1", LocalDate.now().plusDays(5), LocalDate.now().plusDays(7), "EXCLUDE-001");

//         assertNotNull(result);
//         assertEquals(1, result.size());
//         assertEquals("HOT-ABC123-001-101", result.get(0).getRoomId());
//     }
    
//     @Test
//     void testCreateBooking() {
//         testProperty.setActiveStatus(1); // Make sure property is active
        
//         CreateAccommodationBookingRequestDTO dto = CreateAccommodationBookingRequestDTO.builder()
//                 .propertyId("HOT-ABC123-001")
//                 .roomTypeId("001-Deluxe-1")
//                 .roomId("HOT-ABC123-001-101")
//                 .roomName("Room 101")
//                 .checkIn(LocalDate.now().plusDays(1))
//                 .checkOut(LocalDate.now().plusDays(3))
//                 .customerId(UUID.randomUUID())
//                 .customerName("John Doe")
//                 .customerEmail("john@test.com")
//                 .customerPhone("1234567890")
//                 .breakfast(true)
//                 .capacity(2)
//                 .build();

//         when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
//         when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));
//         when(accommodationBookingRepository.save(any(AccommodationBooking.class))).thenReturn(testBooking);

//         AccommodationBookingResponseDTO result = accommodationBookingRestService.createBooking(dto);

//         assertNotNull(result);
//         verify(accommodationBookingRepository).save(any(AccommodationBooking.class));
//     }

//     @Test
//     void testCreateBooking_InvalidDates() {
//         CreateAccommodationBookingRequestDTO dto = CreateAccommodationBookingRequestDTO.builder()
//                 .propertyId("HOT-ABC123-001")
//                 .roomTypeId("001-Deluxe-1")
//                 .roomId("HOT-ABC123-001-101")
//                 .roomName("Room 101")
//                 .checkIn(LocalDate.now().plusDays(3))
//                 .checkOut(LocalDate.now().plusDays(1))
//                 .customerId(UUID.randomUUID())
//                 .customerName("John Doe")
//                 .customerEmail("john@test.com")
//                 .customerPhone("1234567890")
//                 .capacity(2)
//                 .breakfast(true)
//                 .build();

//         when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
//         when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));

//         assertThrows(RuntimeException.class, () -> accommodationBookingRestService.createBooking(dto));
//     }

//     @Test
//     void testCreateBooking_CapacityExceedsRoomType() {
//         CreateAccommodationBookingRequestDTO dto = CreateAccommodationBookingRequestDTO.builder()
//                 .propertyId("HOT-ABC123-001")
//                 .roomTypeId("001-Deluxe-1")
//                 .roomId("HOT-ABC123-001-101")
//                 .roomName("Room 101")
//                 .checkIn(LocalDate.now().plusDays(1))
//                 .checkOut(LocalDate.now().plusDays(3))
//                 .customerId(UUID.randomUUID())
//                 .customerName("John Doe")
//                 .customerEmail("john@test.com")
//                 .customerPhone("1234567890")
//                 .breakfast(true)
//                 .capacity(5) // Exceeds room type capacity of 2
//                 .build();

//         when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
//         when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));

//         assertThrows(RuntimeException.class, () -> accommodationBookingRestService.createBooking(dto));
//     }

//     @Test
//     void testCreateBooking_RoomNotAvailable() {
//         // Set room as unavailable
//         testRoom.setActiveRoom(0);
        
//         CreateAccommodationBookingRequestDTO dto = CreateAccommodationBookingRequestDTO.builder()
//                 .propertyId("HOT-ABC123-001")
//                 .roomTypeId("001-Deluxe-1")
//                 .roomId("HOT-ABC123-001-101")
//                 .roomName("Room 101")
//                 .checkIn(LocalDate.now().plusDays(1))
//                 .checkOut(LocalDate.now().plusDays(3))
//                 .customerId(UUID.randomUUID())
//                 .customerName("John Doe")
//                 .customerEmail("john@test.com")
//                 .customerPhone("1234567890")
//                 .breakfast(true)
//                 .capacity(2)
//                 .build();

//         when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
//         when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));

//         assertThrows(RuntimeException.class, () -> accommodationBookingRestService.createBooking(dto));
//     }

//     @Test
//     void testCreateBooking_WithoutBreakfast() {
//         testProperty.setActiveStatus(1); // Make sure property is active
        
//         CreateAccommodationBookingRequestDTO dto = CreateAccommodationBookingRequestDTO.builder()
//                 .propertyId("HOT-ABC123-001")
//                 .roomTypeId("001-Deluxe-1")
//                 .roomId("HOT-ABC123-001-101")
//                 .roomName("Room 101")
//                 .checkIn(LocalDate.now().plusDays(1))
//                 .checkOut(LocalDate.now().plusDays(3))
//                 .customerId(UUID.randomUUID())
//                 .customerName("John Doe")
//                 .customerEmail("john@test.com")
//                 .customerPhone("1234567890")
//                 .breakfast(false) // No breakfast
//                 .capacity(2)
//                 .build();

//         when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
//         when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));
//         when(accommodationBookingRepository.save(any(AccommodationBooking.class))).thenReturn(testBooking);

//         AccommodationBookingResponseDTO result = accommodationBookingRestService.createBooking(dto);

//         assertNotNull(result);
//         verify(accommodationBookingRepository).save(any(AccommodationBooking.class));
//     }

//     @Test
//     void testGetRoomDetail() {
//         when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));

//         CreateAccommodationBookingDetailDTO result = accommodationBookingRestService.getRoomDetail("HOT-ABC123-001-101");

//         assertNotNull(result);
//         assertEquals("HOT-ABC123-001-101", result.getRoomId());
//         assertEquals("Room 101", result.getRoomName());
//     }

//     @Test
//     void testGetRoomDetail_RoomNotFound() {
//         when(roomRepository.findById("NONEXISTENT-ROOM")).thenReturn(Optional.empty());

//         assertThrows(RuntimeException.class, () -> 
//             accommodationBookingRestService.getRoomDetail("NONEXISTENT-ROOM"));
//     }

//     @Test
//     void testUpdateAccommodationBooking() {
//         UpdateAccommodationBookingRequestDTO dto = UpdateAccommodationBookingRequestDTO.builder()
//                 .bookingId("BOOK-001")
//                 .propertyId("HOT-ABC123-001")
//                 .roomTypeId("001-Deluxe-1")
//                 .roomId("HOT-ABC123-001-101")
//                 .roomName("Room 101")
//                 .checkIn(LocalDate.now().plusDays(1))
//                 .checkOut(LocalDate.now().plusDays(3))
//                 .customerId(UUID.randomUUID())
//                 .customerName("John Updated")
//                 .customerEmail("john@test.com")
//                 .customerPhone("1234567890")
//                 .breakfast(true)
//                 .capacity(2)  // Tambahkan capacity yang missing
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
//         when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
//         when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));
//         when(accommodationBookingRepository.save(any(AccommodationBooking.class))).thenReturn(testBooking);

//         AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.updateAccommodationBooking(dto);

//         assertNotNull(result);
//         verify(accommodationBookingRepository).save(any(AccommodationBooking.class));
//     }

//     @Test
//     void testUpdateAccommodationBooking_BookingNotFound() {
//         UpdateAccommodationBookingRequestDTO dto = UpdateAccommodationBookingRequestDTO.builder()
//                 .bookingId("NONEXISTENT-BOOKING")
//                 .propertyId("HOT-ABC123-001")
//                 .roomTypeId("001-Deluxe-1")
//                 .roomId("HOT-ABC123-001-101")
//                 .roomName("Room 101")
//                 .checkIn(LocalDate.now().plusDays(1))
//                 .checkOut(LocalDate.now().plusDays(3))
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("NONEXISTENT-BOOKING")).thenReturn(Optional.empty());

//         assertThrows(RuntimeException.class, () -> 
//             accommodationBookingRestService.updateAccommodationBooking(dto));
//     }

//     @Test
//     void testUpdateAccommodationBooking_InvalidStatus() {
//         testBooking.setStatus(2); // Cancelled status
        
//         UpdateAccommodationBookingRequestDTO dto = UpdateAccommodationBookingRequestDTO.builder()
//                 .bookingId("BOOK-001")
//                 .propertyId("HOT-ABC123-001")
//                 .roomTypeId("001-Deluxe-1")
//                 .roomId("HOT-ABC123-001-101")
//                 .roomName("Room 101")
//                 .checkIn(LocalDate.now().plusDays(1))
//                 .checkOut(LocalDate.now().plusDays(3))
//                 .capacity(2)
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));

//         assertThrows(RuntimeException.class, () -> 
//             accommodationBookingRestService.updateAccommodationBooking(dto));
//     }

//     @Test
//     void testUpdateAccommodationBooking_HasRefundOrExtraPay() {
//         testBooking.setRefund(50000); // Has refund
        
//         UpdateAccommodationBookingRequestDTO dto = UpdateAccommodationBookingRequestDTO.builder()
//                 .bookingId("BOOK-001")
//                 .propertyId("HOT-ABC123-001")
//                 .roomTypeId("001-Deluxe-1")
//                 .roomId("HOT-ABC123-001-101")
//                 .roomName("Room 101")
//                 .checkIn(LocalDate.now().plusDays(1))
//                 .checkOut(LocalDate.now().plusDays(3))
//                 .capacity(2)
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));

//         assertThrows(RuntimeException.class, () -> 
//             accommodationBookingRestService.updateAccommodationBooking(dto));
//     }

//     @Test
//     void testUpdateAccommodationBooking_RoomUnavailable() {
//         Room unavailableRoom = testRoom.toBuilder()
//                 .roomId("HOT-ABC123-001-102")
//                 .availabilityStatus(0) // Unavailable
//                 .build();
        
//         UpdateAccommodationBookingRequestDTO dto = UpdateAccommodationBookingRequestDTO.builder()
//                 .bookingId("BOOK-001")
//                 .propertyId("HOT-ABC123-001")
//                 .roomTypeId("001-Deluxe-1")
//                 .roomId("HOT-ABC123-001-102")
//                 .roomName("Room 102")
//                 .checkIn(LocalDate.now().plusDays(1))
//                 .checkOut(LocalDate.now().plusDays(3))
//                 .capacity(2)
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
//         when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
//         when(roomRepository.findById("HOT-ABC123-001-102")).thenReturn(Optional.of(unavailableRoom));

//         assertThrows(RuntimeException.class, () -> 
//             accommodationBookingRestService.updateAccommodationBooking(dto));
//     }

//     @Test
//     void testUpdateAccommodationBooking_PaidStatusPriceIncrease() {
//         testBooking.setStatus(1); // Paid status
//         testBooking.setTotalPrice(500000); // Lower price
        
//         UpdateAccommodationBookingRequestDTO dto = UpdateAccommodationBookingRequestDTO.builder()
//                 .bookingId("BOOK-001")
//                 .propertyId("HOT-ABC123-001")
//                 .roomTypeId("001-Deluxe-1")
//                 .roomId("HOT-ABC123-001-101")
//                 .roomName("Room 101")
//                 .checkIn(LocalDate.now().plusDays(1))
//                 .checkOut(LocalDate.now().plusDays(5)) // Longer stay = higher price
//                 .capacity(2)
//                 .breakfast(true)
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
//         when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
//         when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));
//         when(accommodationBookingRepository.save(any(AccommodationBooking.class))).thenReturn(testBooking);

//         AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.updateAccommodationBooking(dto);

//         assertNotNull(result);
//         verify(accommodationBookingRepository).save(any(AccommodationBooking.class));
//     }

//     @Test
//     void testUpdateAccommodationBooking_PaidStatusPriceDecrease() {
//         testBooking.setStatus(1); // Paid status
//         testBooking.setTotalPrice(2000000); // Higher price
        
//         UpdateAccommodationBookingRequestDTO dto = UpdateAccommodationBookingRequestDTO.builder()
//                 .bookingId("BOOK-001")
//                 .propertyId("HOT-ABC123-001")
//                 .roomTypeId("001-Deluxe-1")
//                 .roomId("HOT-ABC123-001-101")
//                 .roomName("Room 101")
//                 .checkIn(LocalDate.now().plusDays(1))
//                 .checkOut(LocalDate.now().plusDays(2)) // Shorter stay = lower price
//                 .capacity(2)
//                 .breakfast(false) // No breakfast
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
//         when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
//         when(roomRepository.findById("HOT-ABC123-001-101")).thenReturn(Optional.of(testRoom));
//         when(accommodationBookingRepository.save(any(AccommodationBooking.class))).thenReturn(testBooking);

//         AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.updateAccommodationBooking(dto);

//         assertNotNull(result);
//         verify(accommodationBookingRepository).save(any(AccommodationBooking.class));
//     }

//     @Test
//     void testPayAccommodationBooking() {
//         PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
//                 .bookingAccommmodationId("BOOK-001")
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
//         when(accommodationBookingRepository.save(any(AccommodationBooking.class))).thenReturn(testBooking);
//         when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

//         AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.payAccommodationBooking(dto);

//         assertNotNull(result);
//         verify(accommodationBookingRepository).save(any(AccommodationBooking.class));
//         verify(propertyRepository).save(any(Property.class));
//     }

//     @Test
//     void testPayAccommodationBooking_WithExtraPay() {
//         testBooking.setExtraPay(100000);
        
//         PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
//                 .bookingAccommmodationId("BOOK-001")
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
//         when(accommodationBookingRepository.save(any(AccommodationBooking.class))).thenReturn(testBooking);
//         when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

//         AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.payAccommodationBooking(dto);

//         assertNotNull(result);
//         verify(accommodationBookingRepository).save(any(AccommodationBooking.class));
//         verify(propertyRepository).save(any(Property.class));
//     }

//     @Test
//     void testCancelAccommodationBooking() {
//         PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
//                 .bookingAccommmodationId("BOOK-001")
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
//         when(accommodationBookingRepository.save(any(AccommodationBooking.class))).thenReturn(testBooking);
//         when(roomRepository.save(any(Room.class))).thenReturn(testRoom);
//         when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

//         AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.cancelAccommodationBooking(dto);

//         assertNotNull(result);
//         verify(accommodationBookingRepository).save(any(AccommodationBooking.class));
//         verify(roomRepository).save(any(Room.class));
//         verify(propertyRepository).save(any(Property.class));
//     }

//     @Test
//     void testCancelAccommodationBooking_WaitingPaymentWithExtraPay() {
//         testBooking.setStatus(0); // Waiting payment
//         testBooking.setExtraPay(50000);
        
//         PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
//                 .bookingAccommmodationId("BOOK-001")
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
//         when(accommodationBookingRepository.save(any(AccommodationBooking.class))).thenReturn(testBooking);
//         when(roomRepository.save(any(Room.class))).thenReturn(testRoom);
//         when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

//         AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.cancelAccommodationBooking(dto);

//         assertNotNull(result);
//         verify(accommodationBookingRepository).save(any(AccommodationBooking.class));
//     }

//     @Test
//     void testCancelAccommodationBooking_AlreadyCancelled() {
//         testBooking.setStatus(2); // Already cancelled
        
//         PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
//                 .bookingAccommmodationId("BOOK-001")
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
//         when(accommodationBookingRepository.save(any(AccommodationBooking.class))).thenReturn(testBooking);
//         when(roomRepository.save(any(Room.class))).thenReturn(testRoom);
//         when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

//         AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.cancelAccommodationBooking(dto);

//         assertNotNull(result);
//     }

//     @Test
//     void testRefundAccommodationBooking() {
//         testBooking.setRefund(100000);
//         testBooking.setStatus(3);
//         PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
//                 .bookingAccommmodationId("BOOK-001")
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
//         when(accommodationBookingRepository.save(any(AccommodationBooking.class))).thenReturn(testBooking);
//         when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

//         AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.refundAccommodationBooking(dto);

//         assertNotNull(result);
//         verify(accommodationBookingRepository).save(any(AccommodationBooking.class));
//         verify(propertyRepository).save(any(Property.class));
//     }

//     @Test
//     void testRefundAccommodationBooking_BeforeCheckIn() {
//         testBooking.setRefund(50000);
//         testBooking.setStatus(3);
//         testBooking.setCheckInDate(LocalDateTime.now().plusDays(1)); // Future check-in
        
//         PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
//                 .bookingAccommmodationId("BOOK-001")
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
//         when(accommodationBookingRepository.save(any(AccommodationBooking.class))).thenReturn(testBooking);
//         when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

//         AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.refundAccommodationBooking(dto);

//         assertNotNull(result);
//     }

//     @Test
//     void testRefundAccommodationBooking_AfterCheckIn() {
//         testBooking.setRefund(50000);
//         testBooking.setStatus(3);
//         testBooking.setCheckInDate(LocalDateTime.now().minusDays(1)); // Past check-in
        
//         PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
//                 .bookingAccommmodationId("BOOK-001")
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
//         when(accommodationBookingRepository.save(any(AccommodationBooking.class))).thenReturn(testBooking);
//         when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

//         AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.refundAccommodationBooking(dto);

//         assertNotNull(result);
//     }

//     @Test
//     void testCheckPaymentAccommodationBooking() {
//         PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
//                 .bookingAccommmodationId("BOOK-001")
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));

//         AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.checkPaymentAccommodationBooking(dto);

//         assertNotNull(result);
//     }

//     @Test
//     void testCheckPaymentAccommodationBooking_WaitingPaymentExpired() {
//         testBooking.setStatus(0); // Waiting payment
//         testBooking.setCheckInDate(LocalDateTime.now().minusDays(1)); // Past check-in
        
//         PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
//                 .bookingAccommmodationId("BOOK-001")
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
//         when(accommodationBookingRepository.save(any(AccommodationBooking.class))).thenReturn(testBooking);
//         when(roomRepository.save(any(Room.class))).thenReturn(testRoom);
//         when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

//         AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.checkPaymentAccommodationBooking(dto);

//         assertNotNull(result);
//     }

//     @Test
//     void testCheckPaymentAccommodationBooking_PaidAndReady() {
//         testBooking.setStatus(1); // Paid
//         testBooking.setCheckInDate(LocalDateTime.now().minusDays(1)); // Past check-in
        
//         PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
//                 .bookingAccommmodationId("BOOK-001")
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
//         when(accommodationBookingRepository.save(any(AccommodationBooking.class))).thenReturn(testBooking);

//         AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.checkPaymentAccommodationBooking(dto);

//         assertNotNull(result);
//     }

//     @Test
//     void testCheckPaymentAccommodationBooking_RequestRefund() {
//         testBooking.setStatus(3); // Request refund
        
//         PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
//                 .bookingAccommmodationId("BOOK-001")
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));
//         when(accommodationBookingRepository.save(any(AccommodationBooking.class))).thenReturn(testBooking);
//         when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

//         AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.checkPaymentAccommodationBooking(dto);

//         assertNotNull(result);
//     }

//     @Test
//     void testCheckPaymentAccommodationBooking_InvalidStatus() {
//         testBooking.setStatus(99); // Invalid status
        
//         PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
//                 .bookingAccommmodationId("BOOK-001")
//                 .build();

//         when(accommodationBookingRepository.findByBookingId("BOOK-001")).thenReturn(Optional.of(testBooking));

//         assertThrows(RuntimeException.class, () -> 
//             accommodationBookingRestService.checkPaymentAccommodationBooking(dto));
//     }

//     @Test
//     void testIsRoomAvailable_WithOverlappingBookings() {
//         AccommodationBooking overlappingBooking = AccommodationBooking.builder()
//                 .bookingId("BOOK-002")
//                 .checkInDate(LocalDateTime.now().plusDays(2))
//                 .checkOutDate(LocalDateTime.now().plusDays(4))
//                 .status(1) // Paid
//                 .build();
    
//         testRoom.setListAccommodationBooking(Arrays.asList(overlappingBooking));
    
//         List<Room> rooms = Arrays.asList(testRoom);
//         when(roomRepository.findByRoomTypeRoomTypeId("001-Deluxe-1")).thenReturn(rooms);
//         when(accommodationBookingRepository.findByBookingId("EXCLUDE-001")).thenReturn(Optional.empty());

//         List<RoomOptionDTO> result = accommodationBookingRestService.getAvailableRooms(
//             "001-Deluxe-1", LocalDate.now().plusDays(1), LocalDate.now().plusDays(3), "EXCLUDE-001");

//         assertNotNull(result);
//         assertEquals(0, result.size()); // Should be empty due to overlapping booking
//     }

//     @Test
//     void testIsRoomAvailable_WithCancelledBooking() {
//         AccommodationBooking cancelledBooking = AccommodationBooking.builder()
//                 .bookingId("BOOK-002")
//                 .checkInDate(LocalDateTime.now().plusDays(2))
//                 .checkOutDate(LocalDateTime.now().plusDays(4))
//                 .status(2) // Cancelled - should not affect availability
//                 .build();
    
//         testRoom.setListAccommodationBooking(Arrays.asList(cancelledBooking));
    
//         List<Room> rooms = Arrays.asList(testRoom);
//         when(roomRepository.findByRoomTypeRoomTypeId("001-Deluxe-1")).thenReturn(rooms);
//         when(accommodationBookingRepository.findByBookingId("EXCLUDE-001")).thenReturn(Optional.empty());

//         List<RoomOptionDTO> result = accommodationBookingRestService.getAvailableRooms(
//             "001-Deluxe-1", LocalDate.now().plusDays(1), LocalDate.now().plusDays(3), "EXCLUDE-001");

//         assertNotNull(result);
//         assertEquals(1, result.size()); // Should be available since booking is cancelled
//     }

//     @Test
//     void testGetPropertyFromRoom() {
//         Property result = accommodationBookingRestService.getPropertyFromRoom(testRoom);
    
//         assertNotNull(result);
//         assertEquals("HOT-ABC123-001", result.getPropertyId());
//         assertEquals("Test Hotel", result.getPropertyName());
//     }

//     @Test
//     void testConvertToDetailDto_Null() {
//         AccommodationBookingDetailResponseDTO result = accommodationBookingRestService.convertToDetailDto(null);
    
//         assertNull(result);
//     }

//     @Test
//     void testGetIncomeStatistic_EmptyResults() {
//         testBooking.setStatus(4);
//         testBooking.setCheckOutDate(LocalDateTime.of(2023, 5, 15, 12, 0)); // Different month/year
    
//         List<Property> properties = Arrays.asList(testProperty);
//         List<AccommodationBooking> bookings = Arrays.asList(testBooking);
    
//         when(propertyRepository.findAll()).thenReturn(properties);
//         when(accommodationBookingRepository.findAll()).thenReturn(bookings);

//         List<StatisticResponseDTO> result = accommodationBookingRestService.getIncomeStatistic(11, 2024);

//         assertNotNull(result);
//         assertEquals(1, result.size());
//         assertEquals("Test Hotel", result.get(0).getPropertyName());
//         assertEquals(0, result.get(0).getIncome()); // No income for specified month/year
//     }

//     @Test
//     void testGetAvailableRooms_WithExcludedBooking() {
//         AccommodationBooking excludedBooking = AccommodationBooking.builder()
//                 .bookingId("EXCLUDE-001")
//                 .room(testRoom)
//                 .build();
    
//         List<Room> rooms = Arrays.asList(testRoom);
//         when(roomRepository.findByRoomTypeRoomTypeId("001-Deluxe-1")).thenReturn(rooms);
//         when(accommodationBookingRepository.findByBookingId("EXCLUDE-001")).thenReturn(Optional.of(excludedBooking));

//         List<RoomOptionDTO> result = accommodationBookingRestService.getAvailableRooms(
//             "001-Deluxe-1", LocalDate.now().plusDays(5), LocalDate.now().plusDays(7), "EXCLUDE-001");

//         assertNotNull(result);
//         assertEquals(2, result.size()); // Original room + excluded booking room
//     }
// }