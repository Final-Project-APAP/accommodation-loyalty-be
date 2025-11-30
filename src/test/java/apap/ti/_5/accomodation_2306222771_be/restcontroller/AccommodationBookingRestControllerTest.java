package apap.ti._5.accomodation_2306222771_be.restcontroller;

import apap.ti._5.accomodation_2306222771_be.restdto.BaseResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.accommodationbooking.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.accomodationbooking.*;
import apap.ti._5.accomodation_2306222771_be.restservice.AccommodationBookingRestService;
import apap.ti._5.accomodation_2306222771_be.repository.AccommodationBookingRepository;
import apap.ti._5.accomodation_2306222771_be.model.AccommodationBooking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AccommodationBookingRestControllerTest {

    @Mock
    private AccommodationBookingRestService accommodationBookingRestService;

    @Mock
    private AccommodationBookingRepository accommodationBookingRepository;

    @InjectMocks
    private AccommodationBookingRestController controller;

    // Test data
    private AccommodationBookingResponseDTO mockBookingResponse;
    private AccommodationBookingDetailResponseDTO mockBookingDetail;
    private CreateAccommodationBookingRequestDTO createRequest;
    private UpdateAccommodationBookingRequestDTO updateRequest;
    private PaymentStatusAccommodationBookingDTO paymentRequest;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        setupTestData();
    }

    private void setupTestData() {
        // Mock booking response
        mockBookingResponse = AccommodationBookingResponseDTO.builder()
                .bookingId("BOOK-001")
                .propertyName("Hotel Test")
                .roomName("Room 101")
                .checkInDate(LocalDateTime.of(2024, 1, 1, 14, 0))
                .checkOutDate(LocalDateTime.of(2024, 1, 5, 11, 0))
                .totalPrice(1000000)
                .status(0)
                .build();

        // Mock booking detail
        mockBookingDetail = AccommodationBookingDetailResponseDTO.builder()
                .bookingId("BOOK-001")
                .propertyName("Hotel Test")
                .customerId(UUID.randomUUID())
                .customerName("John Doe")
                .customerEmail("john@example.com")
                .customerPhone("081234567890")
                .isBreakfast(true)
                .checkInDate(LocalDateTime.of(2024, 1, 1, 14, 0))
                .checkOutDate(LocalDateTime.of(2024, 1, 5, 11, 0))
                .totalDays(4)
                .totalPrice(1000000)
                .bookingStatus(0)
                .refund(0)
                .roomName("Room 101")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .extraPay(0)
                .build();

        // Mock create request
        createRequest = CreateAccommodationBookingRequestDTO.builder()
                .propertyId("PROP-001")
                .roomTypeId("RT-001")
                .roomId("ROOM-001")
                .roomName("Room 101")
                .checkIn(LocalDate.of(2024, 1, 1))
                .checkOut(LocalDate.of(2024, 1, 5))
                .customerId(UUID.randomUUID())
                .customerName("John Doe")
                .customerEmail("john@example.com")
                .customerPhone("081234567890")
                .breakfast(true)
                .capacity(2)
                .build();

        // Mock update request
        updateRequest = UpdateAccommodationBookingRequestDTO.builder()
                .bookingId("BOOK-001")
                .propertyId("PROP-001")
                .roomTypeId("RT-001")
                .roomId("ROOM-001")
                .roomName("Room 101")
                .checkIn(LocalDate.of(2024, 1, 1))
                .checkOut(LocalDate.of(2024, 1, 5))
                .customerId(UUID.randomUUID())
                .customerName("John Doe Updated")
                .customerEmail("john.updated@example.com")
                .customerPhone("081234567890")
                .breakfast(false)
                .capacity(2)
                .build();

        // Mock payment request
        paymentRequest = PaymentStatusAccommodationBookingDTO.builder()
                .bookingAccommmodationId("BOOK-001")
                .build();
    }

    // ===== GET ALL BOOKINGS TESTS =====
    @Test
    @DisplayName("✅ Get All Bookings - No Filters")
    void getAllAccommodationBookings_WithNoFilters_ShouldReturnAllBookings() {
        // Arrange
        List<AccommodationBookingResponseDTO> mockBookings = Arrays.asList(mockBookingResponse);
        when(accommodationBookingRestService.getAllAccommodationBooking()).thenReturn(mockBookings);

        // Act
        ResponseEntity<BaseResponseDTO<List<AccommodationBookingResponseDTO>>> response = 
            controller.getAllAccommodationBookings(null, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockBookings, response.getBody().getData());
        assertEquals("Bookings retrieved successfully", response.getBody().getMessage());
        assertNotNull(response.getBody().getTimestamp());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        verify(accommodationBookingRestService).getAllAccommodationBooking();
    }

    @Test
    @DisplayName("✅ Get All Bookings - By Status Filter")
    void getAllAccommodationBookings_WithStatusFilter_ShouldReturnFilteredBookings() {
        // Arrange
        Integer status = 1;
        List<AccommodationBookingResponseDTO> mockBookings = Arrays.asList(mockBookingResponse);
        when(accommodationBookingRestService.getAccommodationBookingByStatus(status)).thenReturn(mockBookings);

        // Act
        ResponseEntity<BaseResponseDTO<List<AccommodationBookingResponseDTO>>> response = 
            controller.getAllAccommodationBookings(status, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockBookings, response.getBody().getData());
        verify(accommodationBookingRestService).getAccommodationBookingByStatus(status);
        verify(accommodationBookingRestService, never()).getAllAccommodationBooking();
    }

    @Test
    @DisplayName("✅ Get All Bookings - By Search Filter")
    void getAllAccommodationBookings_WithSearchFilter_ShouldReturnFilteredBookings() {
        // Arrange
        String search = "BOOK-001";
        List<AccommodationBookingResponseDTO> mockBookings = Arrays.asList(mockBookingResponse);
        when(accommodationBookingRestService.getAccommodationBookingBySearch(search)).thenReturn(mockBookings);

        // Act
        ResponseEntity<BaseResponseDTO<List<AccommodationBookingResponseDTO>>> response = 
            controller.getAllAccommodationBookings(null, search);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockBookings, response.getBody().getData());
        verify(accommodationBookingRestService).getAccommodationBookingBySearch(search);
    }

    @Test
    @DisplayName("✅ Get All Bookings - Both Status & Search Filter")
    void getAllAccommodationBookings_WithBothFilters_ShouldReturnFilteredBookings() {
        // Arrange
        Integer status = 1;
        String search = "BOOK-001";
        List<AccommodationBookingResponseDTO> mockBookings = Arrays.asList(mockBookingResponse);
        when(accommodationBookingRestService.getAccommodationBookingByStatusAndSearch(status, search))
            .thenReturn(mockBookings);

        // Act
        ResponseEntity<BaseResponseDTO<List<AccommodationBookingResponseDTO>>> response = 
            controller.getAllAccommodationBookings(status, search);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockBookings, response.getBody().getData());
        verify(accommodationBookingRestService).getAccommodationBookingByStatusAndSearch(status, search);
    }

    @Test
    @DisplayName("✅ Get All Bookings - Empty Result")
    void getAllAccommodationBookings_WithEmptyResult_ShouldReturnEmptyList() {
        // Arrange
        when(accommodationBookingRestService.getAllAccommodationBooking()).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<BaseResponseDTO<List<AccommodationBookingResponseDTO>>> response = 
            controller.getAllAccommodationBookings(null, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().getData().isEmpty());
    }

    // ===== GET BOOKING DETAIL TESTS =====
    @Test
    @DisplayName("✅ Get Booking Detail - Valid ID")
    void getAccommodationBookingDetailById_WithValidId_ShouldReturnBookingDetail() {
        // Arrange
        String bookingId = "BOOK-001";
        when(accommodationBookingRestService.getAccommodationBookingDetailByBookingId(bookingId))
            .thenReturn(mockBookingDetail);

        // Act
        ResponseEntity<BaseResponseDTO<AccommodationBookingDetailResponseDTO>> response = 
            controller.getAccommodationBookingDetailById(bookingId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockBookingDetail, response.getBody().getData());
        assertEquals("Booking detail retrieved successfully", response.getBody().getMessage());
    }

    @Test
    @DisplayName("❌ Get Booking Detail - Invalid ID")
    void getAccommodationBookingDetailById_WithInvalidId_ShouldReturnNotFound() {
        // Arrange
        String bookingId = "INVALID-ID";
        when(accommodationBookingRestService.getAccommodationBookingDetailByBookingId(bookingId))
            .thenThrow(new RuntimeException("Booking not found"));

        // Act
        ResponseEntity<BaseResponseDTO<AccommodationBookingDetailResponseDTO>> response = 
            controller.getAccommodationBookingDetailById(bookingId);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Booking not found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    @DisplayName("✅ Get Booking Detail for Update - Valid ID")
    void getAccommodationBookingDetailUpdate_WithValidId_ShouldReturnBookingDetail() {
        // Arrange
        String bookingId = "BOOK-001";
        when(accommodationBookingRestService.getAccommodationBookingDetailByBookingId(bookingId))
            .thenReturn(mockBookingDetail);

        // Act
        ResponseEntity<BaseResponseDTO<AccommodationBookingDetailResponseDTO>> response = 
            controller.getAccommodationBookingDetailUpdate(bookingId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockBookingDetail, response.getBody().getData());
    }

    // ===== CREATE BOOKING FORM TESTS =====
    @Test
    @DisplayName("✅ Get Create Booking Form - Available Properties")
    void getCreateBookingForm_ShouldReturnAvailableProperties() {
        // Arrange
        PropertyOptionDTO property1 = PropertyOptionDTO.builder()
                .propertyId("PROP-001")
                .propertyName("Hotel A")
                .type(1)
                .address("Address A")
                .build();
        
        PropertyOptionDTO property2 = PropertyOptionDTO.builder()
                .propertyId("PROP-002")
                .propertyName("Hotel B")
                .type(2)
                .address("Address B")
                .build();

        List<PropertyOptionDTO> mockProperties = Arrays.asList(property1, property2);
        when(accommodationBookingRestService.getAvailableProperties()).thenReturn(mockProperties);

        // Act
        ResponseEntity<BaseResponseDTO<List<PropertyOptionDTO>>> response = 
            controller.getCreateBookingForm();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockProperties, response.getBody().getData());
        assertEquals(2, response.getBody().getData().size());
    }

    @Test
    @DisplayName("❌ Get Create Booking Form - Exception")
    void getCreateBookingForm_WithException_ShouldReturnBadRequest() {
        // Arrange
        when(accommodationBookingRestService.getAvailableProperties())
            .thenThrow(new RuntimeException("No properties available"));

        // Act
        ResponseEntity<BaseResponseDTO<List<PropertyOptionDTO>>> response = 
            controller.getCreateBookingForm();

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("No properties available", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    @DisplayName("✅ Get Room Detail - Valid Room ID")
    void getCreateBookingForm_WithRoomId_ShouldReturnRoomDetail() {
        // Arrange
        String roomId = "ROOM-001";
        CreateAccommodationBookingDetailDTO mockDetail = CreateAccommodationBookingDetailDTO.builder()
                .roomId("ROOM-001")
                .propertyId("PROP-001")
                .roomTypeId("RT-001")
                .roomName("Room 101")
                .build();
        
        when(accommodationBookingRestService.getRoomDetail(roomId)).thenReturn(mockDetail);

        // Act
        ResponseEntity<BaseResponseDTO<CreateAccommodationBookingDetailDTO>> response = 
            controller.getCreateBookingForm(roomId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockDetail, response.getBody().getData());
    }

    @Test
    @DisplayName("❌ Get Room Detail - Invalid Room ID")
    void getCreateBookingForm_WithInvalidRoomId_ShouldReturnBadRequest() {
        // Arrange
        String roomId = "INVALID-ROOM";
        when(accommodationBookingRestService.getRoomDetail(roomId))
            .thenThrow(new RuntimeException("Room not found"));

        // Act
        ResponseEntity<BaseResponseDTO<CreateAccommodationBookingDetailDTO>> response = 
            controller.getCreateBookingForm(roomId);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Room not found", response.getBody().getMessage());
    }

    // ===== ROOM TYPES AND ROOMS TESTS =====
    @Test
    @DisplayName("✅ Get Room Types By Property - Valid Property ID")
    void getRoomTypesByProperty_WithValidPropertyId_ShouldReturnRoomTypes() {
        // Arrange
        String propertyId = "PROP-001";
        RoomTypeOptionDTO roomType1 = RoomTypeOptionDTO.builder()
                .roomTypeId("RT-001")
                .name("Standard Room")
                .price(500000)
                .capacity(2)
                .facility("AC, TV, WiFi")
                .floor(1)
                .build();

        List<RoomTypeOptionDTO> mockRoomTypes = Arrays.asList(roomType1);
        when(accommodationBookingRestService.getRoomTypesByProperty(propertyId)).thenReturn(mockRoomTypes);

        // Act
        ResponseEntity<BaseResponseDTO<List<RoomTypeOptionDTO>>> response = 
            controller.getRoomTypesByProperty(propertyId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockRoomTypes, response.getBody().getData());
    }

    @Test
    @DisplayName("❌ Get Room Types By Property - Invalid Property ID")
    void getRoomTypesByProperty_WithInvalidPropertyId_ShouldReturnBadRequest() {
        // Arrange
        String propertyId = "INVALID-PROP";
        when(accommodationBookingRestService.getRoomTypesByProperty(propertyId))
            .thenThrow(new RuntimeException("Property not found"));

        // Act
        ResponseEntity<BaseResponseDTO<List<RoomTypeOptionDTO>>> response = 
            controller.getRoomTypesByProperty(propertyId);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Property not found", response.getBody().getMessage());
    }

    @Test
    @DisplayName("✅ Get Available Rooms - Valid Parameters")
    void getAvailableRooms_WithValidParameters_ShouldReturnAvailableRooms() {
        // Arrange
        String roomTypeId = "RT-001";
        LocalDate checkIn = LocalDate.of(2024, 1, 1);
        LocalDate checkOut = LocalDate.of(2024, 1, 5);
        String excludeBookingId = "BOOK-001";
        
        RoomOptionDTO room1 = RoomOptionDTO.builder()
                .roomId("ROOM-001")
                .name("Room 101")
                .availabilityStatus(1)
                .roomTypeName("Standard Room")
                .price(500000)
                .build();

        List<RoomOptionDTO> mockRooms = Arrays.asList(room1);
        when(accommodationBookingRestService.getAvailableRooms(roomTypeId, checkIn, checkOut, excludeBookingId))
            .thenReturn(mockRooms);

        // Act
        ResponseEntity<BaseResponseDTO<List<RoomOptionDTO>>> response = 
            controller.getAvailableRooms(roomTypeId, checkIn, checkOut, excludeBookingId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockRooms, response.getBody().getData());
    }

    @Test
    @DisplayName("✅ Get Available Rooms - Without Exclude Booking ID")
    void getAvailableRooms_WithoutExcludeBookingId_ShouldReturnAvailableRooms() {
        // Arrange
        String roomTypeId = "RT-001";
        LocalDate checkIn = LocalDate.of(2024, 1, 1);
        LocalDate checkOut = LocalDate.of(2024, 1, 5);
        
        List<RoomOptionDTO> mockRooms = Arrays.asList(new RoomOptionDTO());
        when(accommodationBookingRestService.getAvailableRooms(roomTypeId, checkIn, checkOut, null))
            .thenReturn(mockRooms);

        // Act
        ResponseEntity<BaseResponseDTO<List<RoomOptionDTO>>> response = 
            controller.getAvailableRooms(roomTypeId, checkIn, checkOut, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("❌ Get Available Rooms - Invalid Room Type ID")
    void getAvailableRooms_WithInvalidRoomTypeId_ShouldReturnBadRequest() {
        // Arrange
        String roomTypeId = "INVALID-RT";
        LocalDate checkIn = LocalDate.of(2024, 1, 1);
        LocalDate checkOut = LocalDate.of(2024, 1, 5);
        
        when(accommodationBookingRestService.getAvailableRooms(roomTypeId, checkIn, checkOut, null))
            .thenThrow(new RuntimeException("Room type not found"));

        // Act
        ResponseEntity<BaseResponseDTO<List<RoomOptionDTO>>> response = 
            controller.getAvailableRooms(roomTypeId, checkIn, checkOut, null);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Room type not found", response.getBody().getMessage());
    }

    // ===== CREATE BOOKING TESTS =====
    @Test
    @DisplayName("✅ Create Booking - Valid Data")
    void createBooking_WithValidData_ShouldReturnCreatedBooking() {
        // Arrange
        when(accommodationBookingRestService.createBooking(createRequest)).thenReturn(mockBookingResponse);

        // Act
        ResponseEntity<BaseResponseDTO<AccommodationBookingResponseDTO>> response = 
            controller.createBooking(createRequest);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(mockBookingResponse, response.getBody().getData());
        assertEquals("Booking created successfully", response.getBody().getMessage());
    }

    @Test
    @DisplayName("❌ Create Booking - Invalid Data")
    void createBooking_WithInvalidData_ShouldReturnBadRequest() {
        // Arrange
        when(accommodationBookingRestService.createBooking(createRequest))
            .thenThrow(new RuntimeException("Invalid booking data"));

        // Act
        ResponseEntity<BaseResponseDTO<AccommodationBookingResponseDTO>> response = 
            controller.createBooking(createRequest);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid booking data", response.getBody().getMessage());
    }

    @Test
    @DisplayName("❌ Create Booking - Room Not Available")
    void createBooking_WithRoomNotAvailable_ShouldReturnBadRequest() {
        // Arrange
        when(accommodationBookingRestService.createBooking(createRequest))
            .thenThrow(new RuntimeException("Room not available for selected dates"));

        // Act
        ResponseEntity<BaseResponseDTO<AccommodationBookingResponseDTO>> response = 
            controller.createBooking(createRequest);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Room not available for selected dates", response.getBody().getMessage());
    }

    // ===== UPDATE BOOKING TESTS =====
    @Test
    @DisplayName("✅ Update Booking - Valid Data")
    void updateAccommodationBooking_WithValidData_ShouldReturnUpdatedBooking() {
        // Arrange
        when(accommodationBookingRestService.updateAccommodationBooking(updateRequest))
            .thenReturn(mockBookingDetail);

        // Act
        ResponseEntity<BaseResponseDTO<AccommodationBookingDetailResponseDTO>> response = 
            controller.updateAccommodationBooking(updateRequest);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockBookingDetail, response.getBody().getData());
        assertEquals("Booking updated successfully", response.getBody().getMessage());
    }

    @Test
    @DisplayName("❌ Update Booking - Invalid Booking ID")
    void updateAccommodationBooking_WithInvalidBookingId_ShouldReturnBadRequest() {
        // Arrange
        when(accommodationBookingRestService.updateAccommodationBooking(updateRequest))
            .thenThrow(new RuntimeException("Booking not found"));

        // Act
        ResponseEntity<BaseResponseDTO<AccommodationBookingDetailResponseDTO>> response = 
            controller.updateAccommodationBooking(updateRequest);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Booking not found", response.getBody().getMessage());
    }

    @Test
    @DisplayName("❌ Update Booking - Invalid Status")
    void updateAccommodationBooking_WithInvalidStatus_ShouldReturnBadRequest() {
        // Arrange
        when(accommodationBookingRestService.updateAccommodationBooking(updateRequest))
            .thenThrow(new RuntimeException("Cannot update booking with current status"));

        // Act
        ResponseEntity<BaseResponseDTO<AccommodationBookingDetailResponseDTO>> response = 
            controller.updateAccommodationBooking(updateRequest);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // ===== PAYMENT TESTS =====
    @Test
    @DisplayName("✅ Pay Booking - Valid Data")
    void payBooking_WithValidData_ShouldReturnUpdatedBooking() {
        // Arrange
        when(accommodationBookingRestService.payAccommodationBooking(paymentRequest))
            .thenReturn(mockBookingDetail);

        // Act
        ResponseEntity<BaseResponseDTO<AccommodationBookingDetailResponseDTO>> response = 
            controller.payBooking(paymentRequest, "test-api-key");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockBookingDetail, response.getBody().getData());
        assertEquals("Payment status updated successfully", response.getBody().getMessage());
    }

    @Test
    @DisplayName("❌ Pay Booking - Invalid Booking ID")
    void payBooking_WithInvalidBookingId_ShouldReturnBadRequest() {
        // Arrange
        when(accommodationBookingRestService.payAccommodationBooking(paymentRequest))
            .thenThrow(new RuntimeException("Booking not found"));

        // Act
        ResponseEntity<BaseResponseDTO<AccommodationBookingDetailResponseDTO>> response = 
            controller.payBooking(paymentRequest, "test-api-key");

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Booking not found", response.getBody().getMessage());
    }

    @Test
    @DisplayName("❌ Pay Booking - Invalid Status")
    void payBooking_WithInvalidStatus_ShouldReturnBadRequest() {
        // Arrange
        when(accommodationBookingRestService.payAccommodationBooking(paymentRequest))
            .thenThrow(new RuntimeException("Cannot pay booking with current status"));

        // Act
        ResponseEntity<BaseResponseDTO<AccommodationBookingDetailResponseDTO>> response = 
            controller.payBooking(paymentRequest, "test-api-key");

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // ===== CANCEL BOOKING TESTS =====
    @Test
    @DisplayName("✅ Cancel Booking - Valid Data")
    void cancelBooking_WithValidData_ShouldReturnCancelledBooking() {
        // Arrange
        when(accommodationBookingRestService.cancelAccommodationBooking(paymentRequest))
            .thenReturn(mockBookingDetail);

        // Act
        ResponseEntity<BaseResponseDTO<AccommodationBookingDetailResponseDTO>> response = 
            controller.cancelBooking(paymentRequest, "test-api-key");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockBookingDetail, response.getBody().getData());
        assertEquals("Booking cancelled successfully", response.getBody().getMessage());
    }

    @Test
    @DisplayName("❌ Cancel Booking - Invalid Booking ID")
    void cancelBooking_WithInvalidBookingId_ShouldReturnBadRequest() {
        // Arrange
        when(accommodationBookingRestService.cancelAccommodationBooking(paymentRequest))
            .thenThrow(new RuntimeException("Booking not found"));

        // Act
        ResponseEntity<BaseResponseDTO<AccommodationBookingDetailResponseDTO>> response = 
            controller.cancelBooking(paymentRequest, "test-api-key");

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Booking not found", response.getBody().getMessage());
    }

    @Test
    @DisplayName("❌ Cancel Booking - Already Cancelled")
    void cancelBooking_WithAlreadyCancelledStatus_ShouldReturnBadRequest() {
        // Arrange
        when(accommodationBookingRestService.cancelAccommodationBooking(paymentRequest))
            .thenThrow(new RuntimeException("Booking already cancelled"));

        // Act
        ResponseEntity<BaseResponseDTO<AccommodationBookingDetailResponseDTO>> response = 
            controller.cancelBooking(paymentRequest, "test-api-key");

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // ===== PROCESS STATUS TESTS =====
    @Test
    @DisplayName("✅ Process All Booking Status - Active Bookings")
    void processAllBookingStatus_WithActiveBookings_ShouldProcessSuccessfully() {
        // Arrange
        AccommodationBooking booking1 = new AccommodationBooking();
        booking1.setBookingId("BOOK-001");
        booking1.setStatus(0);
        
        AccommodationBooking booking2 = new AccommodationBooking();
        booking2.setBookingId("BOOK-002");
        booking2.setStatus(1);

        AccommodationBooking booking3 = new AccommodationBooking();
        booking3.setBookingId("BOOK-003");
        booking3.setStatus(3);

        List<AccommodationBooking> mockBookings = Arrays.asList(booking1, booking2, booking3);
        when(accommodationBookingRepository.findAll()).thenReturn(mockBookings);

        // Act
        ResponseEntity<BaseResponseDTO<String>> response = controller.processAllBookingStatus();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertThat(response.getBody().getData(), containsString("Processed"));
        assertEquals("Status update completed", response.getBody().getMessage());
    }

    @Test
    @DisplayName("✅ Process All Booking Status - No Active Bookings")
    void processAllBookingStatus_WithNoActiveBookings_ShouldReturnZeroProcessed() {
        // Arrange
        AccommodationBooking completedBooking = new AccommodationBooking();
        completedBooking.setBookingId("BOOK-001");
        completedBooking.setStatus(2);

        List<AccommodationBooking> mockBookings = Arrays.asList(completedBooking);
        when(accommodationBookingRepository.findAll()).thenReturn(mockBookings);

        // Act
        ResponseEntity<BaseResponseDTO<String>> response = controller.processAllBookingStatus();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertThat(response.getBody().getData(), containsString("Processed 0"));
    }

    @Test
    @DisplayName("❌ Process All Booking Status - Repository Exception")
    void processAllBookingStatus_WithRepositoryException_ShouldReturnBadRequest() {
        // Arrange
        when(accommodationBookingRepository.findAll())
            .thenThrow(new RuntimeException("Database connection error"));

        // Act
        ResponseEntity<BaseResponseDTO<String>> response = controller.processAllBookingStatus();

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Database connection error", response.getBody().getMessage());
    }

    // ===== STATISTICS TESTS =====
    @Test
    @DisplayName("✅ Get Statistics - Valid Month Year")
    void getStatistics_WithValidMonthYear_ShouldReturnStatistics() {
        // Arrange
        Integer month = 1;
        Integer year = 2024;
        StatisticResponseDTO stat1 = StatisticResponseDTO.builder()
                .propertyName("Hotel A")
                .income(1000000)
                .build();
        
        StatisticResponseDTO stat2 = StatisticResponseDTO.builder()
                .propertyName("Hotel B")
                .income(2000000)
                .build();

        List<StatisticResponseDTO> mockStats = Arrays.asList(stat1, stat2);
        when(accommodationBookingRestService.getIncomeStatistic(month, year)).thenReturn(mockStats);

        // Act
        ResponseEntity<BaseResponseDTO<List<StatisticResponseDTO>>> response = 
            controller.getAllAccommodationBookingStatistic(month, year);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockStats, response.getBody().getData());
        assertEquals("Bookings retrieved successfully", response.getBody().getMessage());
    }

    @Test
    @DisplayName("✅ Get Statistics - Empty Result")
    void getStatistics_WithEmptyResult_ShouldReturnEmptyList() {
        // Arrange
        Integer month = 12;
        Integer year = 2025;
        when(accommodationBookingRestService.getIncomeStatistic(month, year))
            .thenReturn(new ArrayList<>());

        // Act
        ResponseEntity<BaseResponseDTO<List<StatisticResponseDTO>>> response = 
            controller.getAllAccommodationBookingStatistic(month, year);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().getData().isEmpty());
    }

    @Test
    @DisplayName("✅ Response Structure - All Fields Present")
    void responseStructure_ShouldContainAllRequiredFields() {
        // Arrange
        List<AccommodationBookingResponseDTO> mockBookings = Arrays.asList(mockBookingResponse);
        when(accommodationBookingRestService.getAllAccommodationBooking()).thenReturn(mockBookings);

        // Act
        ResponseEntity<BaseResponseDTO<List<AccommodationBookingResponseDTO>>> response = 
            controller.getAllAccommodationBookings(null, null);

        // Assert
        assertNotNull(response.getBody().getStatus());
        assertNotNull(response.getBody().getMessage());
        assertNotNull(response.getBody().getTimestamp());
        assertNotNull(response.getBody().getData());
    }
}
