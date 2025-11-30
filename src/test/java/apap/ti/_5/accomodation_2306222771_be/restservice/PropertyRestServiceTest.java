package apap.ti._5.accomodation_2306222771_be.restservice;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.property.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.roomtype.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.property.*;
import apap.ti._5.accomodation_2306222771_be.security.jwt.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("PropertyRestService Unit Tests")
class PropertyRestServiceTest {

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private RoomTypeRepository roomTypeRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private AccommodationBookingRepository accommodationBookingRepository;

    @Mock
    private WebClient.Builder webClientBuilder;

    @InjectMocks
    private PropertyRestServiceImpl propertyRestService;

    private UUID ownerId;
    private Property testProperty;
    private RoomType testRoomType;
    private Room testRoom;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ownerId = UUID.randomUUID();

        testProperty = Property.builder()
                .propertyId("HOT-ABC-001")
                .propertyName("Test Hotel")
                .type(1)
                .address("123 Test Street")
                .province(31)
                .description("A test hotel")
                .totalRoom(2)
                .activeStatus(1)
                .income(0)
                .ownerName("John Owner")
                .ownerId(ownerId)
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .listRoomType(new ArrayList<>()) // ✅ Empty mutable list
                .build();

        testRoomType = RoomType.builder()
                .roomTypeId("001-Deluxe-1")
                .name("Deluxe Room")
                .price(500000)
                .description("Spacious deluxe room")
                .capacity(2)
                .facility("AC, TV, WiFi")
                .floor(1)
                .property(testProperty)
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .listRoom(new ArrayList<>()) // ✅ Empty mutable list
                .build();

        testRoom = Room.builder()
                .roomId("HOT-ABC-001-101")
                .name("101")
                .availabilityStatus(1)
                .activeRoom(1)
                .maintenanceStart(LocalDateTime.now().minusDays(1))
                .maintenanceEnd(LocalDateTime.now().minusDays(1))
                .roomType(testRoomType)
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .listAccommodationBooking(new ArrayList<>()) // ✅ Empty mutable list
                .build();

        // ✅ Add items to mutable lists
        testRoomType.getListRoom().add(testRoom);
        testProperty.getListRoomType().add(testRoomType);
    }

    // ✅ FIX: Mock JwtUtils for getAllProperty
    @Test
    @DisplayName("✅ Get All Properties - Success")
    void testGetAllProperty() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);

            List<Property> properties = Arrays.asList(testProperty);
            when(propertyRepository.findAll()).thenReturn(properties);

            List<PropertyResponseDTO> result = propertyRestService.getAllProperty();

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("HOT-ABC-001", result.get(0).getPropertyId());
            verify(propertyRepository).findAll();
        }
    }

    @Test
    @DisplayName("✅ Get All Properties - By Owner")
    void testGetAllProperty_ByOwner() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(ownerId);

            List<Property> properties = Arrays.asList(testProperty);
            when(propertyRepository.findByOwnerId(ownerId)).thenReturn(properties);

            List<PropertyResponseDTO> result = propertyRestService.getAllProperty();

            assertNotNull(result);
            assertEquals(1, result.size());
            verify(propertyRepository).findByOwnerId(ownerId);
        }
    }

    @Test
    @DisplayName("✅ Get Total Property Count")
    void testTotalProperty() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);

            List<Property> properties = Arrays.asList(testProperty);
            when(propertyRepository.findAll()).thenReturn(properties);

            int result = propertyRestService.totalProperty();

            assertEquals(1, result);
        }
    }

    @Test
    @DisplayName("✅ Get Property By Type")
    void testGetPropertyByType() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);

            List<Property> properties = Arrays.asList(testProperty);
            when(propertyRepository.findByType(1)).thenReturn(properties);

            List<PropertyResponseDTO> result = propertyRestService.getPropertyByType(1);

            assertNotNull(result);
            assertEquals(1, result.size());
            verify(propertyRepository).findByType(1);
        }
    }

    @Test
    @DisplayName("✅ Get Property By Status")
    void testGetPropertyByStatus() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);

            List<Property> properties = Arrays.asList(testProperty);
            when(propertyRepository.findByActiveStatus(1)).thenReturn(properties);

            List<PropertyResponseDTO> result = propertyRestService.getPropertyByStatus(1);

            assertNotNull(result);
            assertEquals(1, result.size());
            verify(propertyRepository).findByActiveStatus(1);
        }
    }

    @Test
    @DisplayName("✅ Get Property By Type And Status")
    void testGetPropertyByTypeAndActiveStatus() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);

            List<Property> properties = Arrays.asList(testProperty);
            when(propertyRepository.findByTypeAndActiveStatus(1, 1)).thenReturn(properties);

            List<PropertyResponseDTO> result = propertyRestService.getPropertyByTypeAndActiveStatus(1, 1);

            assertNotNull(result);
            assertEquals(1, result.size());
            verify(propertyRepository).findByTypeAndActiveStatus(1, 1);
        }
    }

    @Test
    @DisplayName("✅ Get Property By ID")
    void testGetPropertyById() {
        when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));

        PropertyDetailResponseDTO result = propertyRestService.getPropertyById("HOT-ABC-001");

        assertNotNull(result);
        assertEquals("HOT-ABC-001", result.getPropertyId());
        assertEquals("Test Hotel", result.getPropertyName());
        verify(propertyRepository).findById("HOT-ABC-001");
    }

    @Test
    @DisplayName("❌ Get Property By ID - Not Found")
    void testGetPropertyById_NotFound() {
        when(propertyRepository.findById("INVALID-ID")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> 
            propertyRestService.getPropertyById("INVALID-ID"));
    }

    // ✅ FIX: Mock JwtUtils for createPropertyWithRoomType
    @Test
    @DisplayName("✅ Create Property With Room Type - Success")
    void testCreatePropertyWithRoomType() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            CreateRoomTypeRequestDTO roomTypeDto = CreateRoomTypeRequestDTO.builder()
                    .name("Deluxe Room")
                    .price(500000)
                    .description("Spacious deluxe room")
                    .capacity(2)
                    .facility("AC, TV, WiFi")
                    .floor(1)
                    .unit(2)
                    .build();

            CreatePropertyRequestDTO createRequest = CreatePropertyRequestDTO.builder()
                    .propertyName("New Hotel")
                    .type(1)
                    .address("456 New Street")
                    .province(31)
                    .description("A new hotel")
                    .ownerName("Jane Owner")
                    .ownerId(ownerId)
                    .roomTypes(Arrays.asList(roomTypeDto))
                    .build();

            // ✅ Create fresh property with mutable lists
            Property savedProperty = Property.builder()
                    .propertyId("HOT-ABC-001")
                    .propertyName("Test Hotel")
                    .type(1)
                    .address("123 Test Street")
                    .activeStatus(1)
                    .listRoomType(new ArrayList<>()) // ✅ Mutable!
                    .build();

            RoomType savedRoomType = RoomType.builder()
                    .roomTypeId("001-Deluxe-1")
                    .name("Deluxe Room")
                    .price(500000)
                    .property(savedProperty)
                    .listRoom(new ArrayList<>()) // ✅ Mutable!
                    .build();

            Room savedRoom = Room.builder()
                    .roomId("HOT-ABC-001-101")
                    .name("101")
                    .availabilityStatus(1)
                    .activeRoom(1)
                    .roomType(savedRoomType)
                    .build();

            // Add to lists
            savedRoomType.getListRoom().add(savedRoom);
            savedProperty.getListRoomType().add(savedRoomType);

            when(propertyRepository.save(any(Property.class))).thenReturn(savedProperty);
            when(roomTypeRepository.save(any(RoomType.class))).thenReturn(savedRoomType);
            when(roomRepository.saveAll(anyList())).thenReturn(new ArrayList<>(Arrays.asList(savedRoom)));
            when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor(anyString(), anyInt()))
                    .thenReturn(new ArrayList<>()); // ✅ Mutable!

            PropertyResponseDTO result = propertyRestService.createPropertyWithRoomType(createRequest);

            assertNotNull(result);
            assertNotNull(result.getPropertyId());
            assertEquals("Test Hotel", result.getName());
            verify(propertyRepository).save(any(Property.class));
            verify(roomTypeRepository).save(any(RoomType.class));
        }
    }

    @Test
    @DisplayName("✅ Create Property With Multiple Room Types")
    void testCreatePropertyWithRoomType_MultipleRoomTypes() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            CreateRoomTypeRequestDTO roomType1 = CreateRoomTypeRequestDTO.builder()
                    .name("Deluxe Room")
                    .price(500000)
                    .description("Spacious deluxe room")
                    .capacity(2)
                    .facility("AC, TV, WiFi")
                    .floor(1)
                    .unit(2)
                    .build();

            CreateRoomTypeRequestDTO roomType2 = CreateRoomTypeRequestDTO.builder()
                    .name("Standard Room")
                    .price(300000)
                    .description("Standard room")
                    .capacity(1)
                    .facility("AC, TV")
                    .floor(2)
                    .unit(3)
                    .build();

            CreatePropertyRequestDTO createRequest = CreatePropertyRequestDTO.builder()
                    .propertyName("New Hotel")
                    .type(1)
                    .address("456 New Street")
                    .province(31)
                    .description("A new hotel")
                    .ownerName("Jane Owner")
                    .ownerId(ownerId)
                    .roomTypes(Arrays.asList(roomType1, roomType2))
                    .build();

            // ✅ Create fresh property with mutable lists
            Property savedProperty = Property.builder()
                    .propertyId("HOT-ABC-001")
                    .propertyName("Test Hotel")
                    .type(1)
                    .activeStatus(1)
                    .listRoomType(new ArrayList<>()) // ✅ Mutable!
                    .build();

            RoomType savedRoomType = RoomType.builder()
                    .roomTypeId("001-Deluxe-1")
                    .name("Deluxe Room")
                    .price(500000)
                    .property(savedProperty)
                    .listRoom(new ArrayList<>()) // ✅ Mutable!
                    .build();

            Room savedRoom = Room.builder()
                    .roomId("HOT-ABC-001-101")
                    .name("101")
                    .roomType(savedRoomType)
                    .build();

            savedRoomType.getListRoom().add(savedRoom);
            savedProperty.getListRoomType().add(savedRoomType);

            when(propertyRepository.save(any(Property.class))).thenReturn(savedProperty);
            when(roomTypeRepository.save(any(RoomType.class))).thenReturn(savedRoomType);
            when(roomRepository.saveAll(anyList())).thenReturn(new ArrayList<>(Arrays.asList(savedRoom)));
            when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor(anyString(), anyInt()))
                    .thenReturn(new ArrayList<>()); // ✅ Mutable!

            PropertyResponseDTO result = propertyRestService.createPropertyWithRoomType(createRequest);

            assertNotNull(result);
            verify(propertyRepository).save(any(Property.class));
            verify(roomTypeRepository, times(2)).save(any(RoomType.class));
        }
    }

    @Test
    @DisplayName("❌ Create Property - Access Denied")
    void testCreatePropertyWithRoomType_AccessDenied() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);

            CreateRoomTypeRequestDTO roomTypeDto = CreateRoomTypeRequestDTO.builder()
                    .name("Deluxe Room")
                    .price(500000)
                    .description("Spacious deluxe room")
                    .capacity(2)
                    .facility("AC, TV, WiFi")
                    .floor(1)
                    .unit(2)
                    .build();

            CreatePropertyRequestDTO createRequest = CreatePropertyRequestDTO.builder()
                    .propertyName("New Hotel")
                    .type(1)
                    .address("456 New Street")
                    .province(31)
                    .description("A new hotel")
                    .ownerName("Jane Owner")
                    .ownerId(ownerId)
                    .roomTypes(Arrays.asList(roomTypeDto))
                    .build();

            assertThrows(RuntimeException.class, () -> 
                propertyRestService.createPropertyWithRoomType(createRequest));
        }
    }

    // ✅ FIX: Mock JwtUtils for updatePropertyWithRoomType
    @Test
    @DisplayName("✅ Update Property With Room Type - Success")
    void testUpdatePropertyWithRoomType() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            UpdateRoomTypeRequestDTO roomTypeDto = UpdateRoomTypeRequestDTO.builder()
                    .roomTypeId("001-Deluxe-1")
                    .price(600000)
                    .description("Updated deluxe room")
                    .capacity(3)
                    .facility("AC, TV, WiFi, Balcony")
                    .build();

            UpdatePropertyRequestDTO updateRequest = UpdatePropertyRequestDTO.builder()
                    .propertyId("HOT-ABC-001")
                    .propertyName("Updated Hotel")
                    .address("789 Updated Street")
                    .description("An updated hotel")
                    .propertyType(1)
                    .province(32)
                    .roomTypes(Arrays.asList(roomTypeDto))
                    .build();

            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));
            when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);
            when(roomTypeRepository.save(any(RoomType.class))).thenReturn(testRoomType);

            PropertyResponseDTO result = propertyRestService.updatePropertyWithRoomType(updateRequest);

            assertNotNull(result);
            verify(propertyRepository).findById("HOT-ABC-001");
            verify(roomTypeRepository).findById("001-Deluxe-1");
            verify(propertyRepository).save(any(Property.class));
        }
    }

    @Test
    @DisplayName("❌ Update Property - Property Not Found")
    void testUpdatePropertyWithRoomType_PropertyNotFound() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            UpdateRoomTypeRequestDTO roomTypeDto = UpdateRoomTypeRequestDTO.builder()
                    .roomTypeId("001-Deluxe-1")
                    .price(600000)
                    .description("Updated deluxe room")
                    .capacity(3)
                    .facility("AC, TV, WiFi, Balcony")
                    .build();

            UpdatePropertyRequestDTO updateRequest = UpdatePropertyRequestDTO.builder()
                    .propertyId("INVALID-ID")
                    .propertyName("Updated Hotel")
                    .address("789 Updated Street")
                    .description("An updated hotel")
                    .propertyType(1)
                    .province(32)
                    .roomTypes(Arrays.asList(roomTypeDto))
                    .build();

            when(propertyRepository.findById("INVALID-ID")).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> 
                propertyRestService.updatePropertyWithRoomType(updateRequest));
        }
    }

    @Test
    @DisplayName("❌ Update Property - Room Type Not Found")
    void testUpdatePropertyWithRoomType_RoomTypeNotFound() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            UpdateRoomTypeRequestDTO roomTypeDto = UpdateRoomTypeRequestDTO.builder()
                    .roomTypeId("INVALID-ROOM-TYPE")
                    .price(600000)
                    .description("Updated deluxe room")
                    .capacity(3)
                    .facility("AC, TV, WiFi, Balcony")
                    .build();

            UpdatePropertyRequestDTO updateRequest = UpdatePropertyRequestDTO.builder()
                    .propertyId("HOT-ABC-001")
                    .propertyName("Updated Hotel")
                    .address("789 Updated Street")
                    .description("An updated hotel")
                    .propertyType(1)
                    .province(32)
                    .roomTypes(Arrays.asList(roomTypeDto))
                    .build();

            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));
            when(roomTypeRepository.findById("INVALID-ROOM-TYPE")).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> 
                propertyRestService.updatePropertyWithRoomType(updateRequest));
        }
    }

    @Test
    @DisplayName("❌ Update Property - Property Not Active")
    void testUpdatePropertyWithRoomType_PropertyNotActive() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            testProperty.setActiveStatus(0); // Not active

            UpdateRoomTypeRequestDTO roomTypeDto = UpdateRoomTypeRequestDTO.builder()
                    .roomTypeId("001-Deluxe-1")
                    .price(600000)
                    .description("Updated deluxe room")
                    .capacity(3)
                    .facility("AC, TV, WiFi, Balcony")
                    .build();

            UpdatePropertyRequestDTO updateRequest = UpdatePropertyRequestDTO.builder()
                    .propertyId("HOT-ABC-001")
                    .propertyName("Updated Hotel")
                    .address("789 Updated Street")
                    .description("An updated hotel")
                    .propertyType(1)
                    .province(32)
                    .roomTypes(Arrays.asList(roomTypeDto))
                    .build();

            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));

            assertThrows(RuntimeException.class, () -> 
                propertyRestService.updatePropertyWithRoomType(updateRequest));
        }
    }

    // ✅ FIX: Mock JwtUtils for deletePropertyById
    @Test
    @DisplayName("✅ Delete Property - Success")
    void testDeletePropertyById() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));
            when(accommodationBookingRepository.findAll()).thenReturn(new ArrayList<>());

            PropertyResponseDTO result = propertyRestService.deletePropertyById("HOT-ABC-001");

            assertNotNull(result);
            verify(propertyRepository).findById("HOT-ABC-001");
        }
    }

    @Test
    @DisplayName("❌ Delete Property - With Active Bookings")
    void testDeletePropertyById_WithActiveBookings() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            AccommodationBooking activeBooking = AccommodationBooking.builder()
                    .bookingId("BOOK-001")
                    .room(testRoom)
                    .status(1) // Active
                    .checkOutDate(LocalDateTime.now().plusDays(5))
                    .build();

            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));
            when(accommodationBookingRepository.findAll()).thenReturn(Arrays.asList(activeBooking));

            assertThrows(RuntimeException.class, () -> 
                propertyRestService.deletePropertyById("HOT-ABC-001"));
        }
    }

    @Test
    @DisplayName("❌ Delete Property - Property Not Active")
    void testDeletePropertyById_PropertyNotActive() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            testProperty.setActiveStatus(0);

            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));

            assertThrows(RuntimeException.class, () -> 
                propertyRestService.deletePropertyById("HOT-ABC-001"));
        }
    }

    @Test
    @DisplayName("✅ Get Property Detail By ID")
    void testGetPropertyDetailById() {
        when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));

        PropertyDetailUpdateResponseDTO result = propertyRestService.getPropertyDetailById("HOT-ABC-001");

        assertNotNull(result);
        assertEquals("HOT-ABC-001", result.getPropertyId());
        assertEquals("Test Hotel", result.getPropertyName());
        assertEquals(1, result.getRoomTypes().size());
    }

    @Test
    @DisplayName("✅ Get Property By Search")
    void testGetPropertyBySearch() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);

            when(propertyRepository.findPropertyBySearch("Hotel")).thenReturn(Arrays.asList(testProperty));

            List<PropertyResponseDTO> result = propertyRestService.getPropertyBySearch("Hotel");

            assertNotNull(result);
            assertEquals(1, result.size());
        }
    }

    @Test
    @DisplayName("✅ Get Property By ID And Room By Date")
    void testGetPropertyByIdAndRoomByDate() {
        when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));
        when(roomRepository.saveAll(anyList())).thenReturn(Arrays.asList(testRoom));

        PropertyDetailResponseDTO result = propertyRestService.getPropertyByIdAndRoomByDate(
            "HOT-ABC-001", 
            LocalDate.now().plusDays(5), 
            LocalDate.now().plusDays(10)
        );

        assertNotNull(result);
        assertEquals("HOT-ABC-001", result.getPropertyId());
        verify(propertyRepository).findById("HOT-ABC-001");
    }

    @Test
    @DisplayName("❌ Get Property By Date - Invalid Date Range")
    void testGetPropertyByIdAndRoomByDate_InvalidDates() {
        when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));

        assertThrows(RuntimeException.class, () -> 
            propertyRestService.getPropertyByIdAndRoomByDate(
                "HOT-ABC-001",
                LocalDate.now().plusDays(10),
                LocalDate.now().plusDays(5) // Check-out before check-in
            )
        );
    }

    @Test
    @DisplayName("✅ Convert Property To DTO")
    void testConvertToDto() {
        PropertyResponseDTO result = propertyRestService.convertToDto(testProperty);

        assertNotNull(result);
        assertEquals("HOT-ABC-001", result.getPropertyId());
        assertEquals("Test Hotel", result.getName());
        assertEquals(1, result.getType());
    }

    // ========== ROOM AVAILABILITY TESTS ==========

    @Test
    @DisplayName("✅ Is Room Available - Active Room, No Bookings")
    void testIsRoomAvailable_ActiveRoomNoBookings() {
        testRoom.setActiveRoom(1);
        testRoom.setMaintenanceStart(LocalDateTime.now().minusDays(10));
        testRoom.setMaintenanceEnd(LocalDateTime.now().minusDays(9));
        testRoom.setListAccommodationBooking(new ArrayList<>());

        when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));
        when(roomRepository.saveAll(anyList())).thenReturn(Arrays.asList(testRoom));

        PropertyDetailResponseDTO result = propertyRestService.getPropertyByIdAndRoomByDate(
            "HOT-ABC-001",
            LocalDate.now().plusDays(5),
            LocalDate.now().plusDays(7)
        );

        assertNotNull(result);
        assertEquals(1, result.getRoomTypes().get(0).getRooms().get(0).getStatus());
    }

    @Test
    @DisplayName("❌ Is Room Available - Inactive Room")
    void testIsRoomAvailable_InactiveRoom() {
        testRoom.setActiveRoom(0);
        testRoom.setListAccommodationBooking(new ArrayList<>());

        when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));
        when(roomRepository.saveAll(anyList())).thenReturn(Arrays.asList(testRoom));

        PropertyDetailResponseDTO result = propertyRestService.getPropertyByIdAndRoomByDate(
            "HOT-ABC-001",
            LocalDate.now().plusDays(5),
            LocalDate.now().plusDays(7)
        );

        assertNotNull(result);
        assertEquals(0, result.getRoomTypes().get(0).getRooms().get(0).getStatus());
    }

    @Test
    @DisplayName("❌ Is Room Available - During Maintenance Period")
    void testIsRoomAvailable_DuringMaintenance() {
        LocalDate today = LocalDate.now();
        testRoom.setActiveRoom(1);
        testRoom.setMaintenanceStart(today.plusDays(4).atTime(0, 0));
        testRoom.setMaintenanceEnd(today.plusDays(8).atTime(23, 59));
        testRoom.setListAccommodationBooking(new ArrayList<>());

        when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));
        when(roomRepository.saveAll(anyList())).thenReturn(Arrays.asList(testRoom));

        PropertyDetailResponseDTO result = propertyRestService.getPropertyByIdAndRoomByDate(
            "HOT-ABC-001",
            today.plusDays(5),
            today.plusDays(7)
        );

        assertNotNull(result);
        assertEquals(0, result.getRoomTypes().get(0).getRooms().get(0).getStatus());
    }

    @Test
    @DisplayName("❌ Is Room Available - Has Overlapping Booking")
    void testIsRoomAvailable_OverlappingBooking() {
        LocalDate today = LocalDate.now();
        AccommodationBooking existingBooking = AccommodationBooking.builder()
                .bookingId("BOOK-EXISTING")
                .checkInDate(today.plusDays(4).atTime(14, 0))
                .checkOutDate(today.plusDays(8).atTime(12, 0))
                .status(1) // Active
                .build();

        testRoom.setActiveRoom(1);
        testRoom.setMaintenanceStart(today.minusDays(10).atTime(0, 0));
        testRoom.setMaintenanceEnd(today.minusDays(9).atTime(23, 59));
        testRoom.setListAccommodationBooking(new ArrayList<>());
        testRoom.getListAccommodationBooking().add(existingBooking);

        when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));
        when(roomRepository.saveAll(anyList())).thenReturn(Arrays.asList(testRoom));

        PropertyDetailResponseDTO result = propertyRestService.getPropertyByIdAndRoomByDate(
            "HOT-ABC-001",
            today.plusDays(5),
            today.plusDays(7)
        );

        assertNotNull(result);
        assertEquals(0, result.getRoomTypes().get(0).getRooms().get(0).getStatus());
    }

    @Test
    @DisplayName("✅ Is Room Available - Cancelled Booking Ignored")
    void testIsRoomAvailable_CancelledBookingIgnored() {
        LocalDate today = LocalDate.now();
        AccommodationBooking cancelledBooking = AccommodationBooking.builder()
                .bookingId("BOOK-CANCELLED")
                .checkInDate(today.plusDays(5).atTime(14, 0))
                .checkOutDate(today.plusDays(7).atTime(12, 0))
                .status(2) // Cancelled - should be ignored
                .build();

        testRoom.setActiveRoom(1);
        testRoom.setMaintenanceStart(today.minusDays(10).atTime(0, 0));
        testRoom.setMaintenanceEnd(today.minusDays(9).atTime(23, 59));
        testRoom.setListAccommodationBooking(new ArrayList<>());
        testRoom.getListAccommodationBooking().add(cancelledBooking);

        when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));
        when(roomRepository.saveAll(anyList())).thenReturn(Arrays.asList(testRoom));

        PropertyDetailResponseDTO result = propertyRestService.getPropertyByIdAndRoomByDate(
            "HOT-ABC-001",
            today.plusDays(5),
            today.plusDays(7)
        );

        assertNotNull(result);
        assertEquals(1, result.getRoomTypes().get(0).getRooms().get(0).getStatus());
    }

    @Test
    @DisplayName("✅ Is Room Available - No Bookings List (Null)")
    void testIsRoomAvailable_NullBookingsList() {
        LocalDate today = LocalDate.now();
        testRoom.setActiveRoom(1);
        testRoom.setMaintenanceStart(today.minusDays(10).atTime(0, 0));
        testRoom.setMaintenanceEnd(today.minusDays(9).atTime(23, 59));
        testRoom.setListAccommodationBooking(null); // Null list

        when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));
        when(roomRepository.saveAll(anyList())).thenReturn(Arrays.asList(testRoom));

        PropertyDetailResponseDTO result = propertyRestService.getPropertyByIdAndRoomByDate(
            "HOT-ABC-001",
            today.plusDays(5),
            today.plusDays(7)
        );

        assertNotNull(result);
        assertEquals(1, result.getRoomTypes().get(0).getRooms().get(0).getStatus());
    }

    // ========== GENERATE ID TESTS ==========

    @Test
    @DisplayName("✅ Generate Property ID - Single Digit Counter")
    void testGeneratePropertyId_SingleDigitCounter() {
        String result = propertyRestService.generatePropertyId(1, ownerId);

        assertNotNull(result);
        assertTrue(result.startsWith("HOT-"));
        assertTrue(result.endsWith("-001"));
    }

    @Test
    @DisplayName("✅ Generate Property ID - Villa Type")
    void testGeneratePropertyId_VillaType() {
        String result = propertyRestService.generatePropertyId(2, ownerId);

        assertNotNull(result);
        assertTrue(result.startsWith("VIL-"));
    }

    @Test
    @DisplayName("✅ Generate Property ID - Apartment Type")
    void testGeneratePropertyId_ApartmentType() {
        String result = propertyRestService.generatePropertyId(3, ownerId);

        assertNotNull(result);
        assertTrue(result.startsWith("APT-"));
    }

    @Test
    @DisplayName("✅ Generate Property ID - Other Type")
    void testGeneratePropertyId_OtherType() {
        String result = propertyRestService.generatePropertyId(99, ownerId);

        assertNotNull(result);
        assertTrue(result.startsWith("OTH-"));
    }

    @Test
    @DisplayName("✅ Generate Room Type ID - Single Digit")
    void testGenerateRoomTypeId_SingleDigit() {
        String result = propertyRestService.generateRoomTypeId(1, "Deluxe", 1);

        assertNotNull(result);
        assertEquals("001-Deluxe-1", result);
    }

    @Test
    @DisplayName("✅ Generate Room Type ID - Double Digit")
    void testGenerateRoomTypeId_DoubleDigit() {
        String result = propertyRestService.generateRoomTypeId(25, "Suite", 5);

        assertNotNull(result);
        assertEquals("025-Suite-5", result);
    }

    @Test
    @DisplayName("✅ Generate Room Type ID - Triple Digit")
    void testGenerateRoomTypeId_TripleDigit() {
        String result = propertyRestService.generateRoomTypeId(100, "Economy", 2);

        assertNotNull(result);
        assertEquals("100-Economy-2", result);
    }

    @Test
    @DisplayName("✅ Generate Room Name - Single Digit Room Number")
    void testGenerateRoomName_SingleDigit() {
        String result = propertyRestService.generateRoomName(1, 5);

        assertNotNull(result);
        assertEquals("105", result);
    }

    @Test
    @DisplayName("✅ Generate Room Name - Double Digit Room Number")
    void testGenerateRoomName_DoubleDigit() {
        String result = propertyRestService.generateRoomName(2, 15);

        assertNotNull(result);
        assertEquals("215", result);
    }

    @Test
    @DisplayName("✅ Generate Room ID - Standard Format")
    void testGenerateRoomId_StandardFormat() {
        String result = propertyRestService.generateRoomId("HOT-ABC-001", "101");

        assertNotNull(result);
        assertEquals("HOT-ABC-001-101", result);
    }

    // // ========== EDGE CASES FOR ROOM AVAILABILITY ==========

    // @Test
    // @DisplayName("✅ Check For Duplicates - No Duplicates")
    // void testCheckForDuplicatesInRequest_NoDuplicates() {
    //     CreateRoomTypeRequestDTO roomType1 = CreateRoomTypeRequestDTO.builder()
    //             .name("Deluxe")
    //             .floor(1)
    //             .price(500000)
    //             .capacity(2)
    //             .facility("AC")
    //             .description("Deluxe room")
    //             .unit(2)
    //             .build();

    //     CreateRoomTypeRequestDTO roomType2 = CreateRoomTypeRequestDTO.builder()
    //             .name("Standard")
    //             .floor(2)
    //             .price(300000)
    //             .capacity(1)
    //             .facility("AC")
    //             .description("Standard room")
    //             .unit(3)
    //             .build();

    //     // Should not throw exception
    //     assertDoesNotThrow(() -> {
    //         propertyRestService.createPropertyWithRoomType(
    //             CreatePropertyRequestDTO.builder()
    //                 .propertyName("Test")
    //                 .type(1)
    //                 .address("Test")
    //                 .province(31)
    //                 .description("Test")
    //                 .ownerName("Test")
    //                 .ownerId(ownerId)
    //                 .roomTypes(Arrays.asList(roomType1, roomType2))
    //                 .build()
    //         );
    //     });
    // }

    @Test
    @DisplayName("❌ Check For Duplicates - Same Name Same Floor")
    void testCheckForDuplicatesInRequest_DuplicateSameName() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            CreateRoomTypeRequestDTO roomType1 = CreateRoomTypeRequestDTO.builder()
                    .name("Deluxe")
                    .floor(1)
                    .price(500000)
                    .capacity(2)
                    .facility("AC")
                    .description("Deluxe room")
                    .unit(2)
                    .build();

            CreateRoomTypeRequestDTO roomType2 = CreateRoomTypeRequestDTO.builder()
                    .name("Deluxe") // Same name
                    .floor(1) // Same floor
                    .price(400000)
                    .capacity(1)
                    .facility("AC")
                    .description("Another deluxe")
                    .unit(2)
                    .build();

            CreatePropertyRequestDTO createRequest = CreatePropertyRequestDTO.builder()
                    .propertyName("Test Hotel")
                    .type(1)
                    .address("Test Address")
                    .province(31)
                    .description("Test")
                    .ownerName("Test Owner")
                    .ownerId(ownerId)
                    .roomTypes(Arrays.asList(roomType1, roomType2))
                    .build();

            assertThrows(RuntimeException.class, () -> 
                propertyRestService.createPropertyWithRoomType(createRequest));
        }
    }

    @Test
    @DisplayName("✅ Get Next Room Number For Floor - First Room")
    void testGetNextRoomNumberForFloor_FirstRoom() {
        when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor("HOT-ABC-001", 1))
                .thenReturn(new ArrayList<>());

        // Access through creating property with rooms
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            CreateRoomTypeRequestDTO roomTypeDto = CreateRoomTypeRequestDTO.builder()
                    .name("Deluxe")
                    .floor(1)
                    .price(500000)
                    .capacity(2)
                    .facility("AC")
                    .description("Deluxe room")
                    .unit(2)
                    .build();

            CreatePropertyRequestDTO createRequest = CreatePropertyRequestDTO.builder()
                    .propertyName("New Hotel")
                    .type(1)
                    .address("New Address")
                    .province(31)
                    .description("New hotel")
                    .ownerName("New Owner")
                    .ownerId(ownerId)
                    .roomTypes(Arrays.asList(roomTypeDto))
                    .build();

            Property savedProperty = Property.builder()
                    .propertyId("HOT-NEW-001")
                    .propertyName("New Hotel")
                    .type(1)
                    .activeStatus(1)
                    .listRoomType(new ArrayList<>())
                    .build();

            RoomType savedRoomType = RoomType.builder()
                    .roomTypeId("001-Deluxe-1")
                    .name("Deluxe")
                    .price(500000)
                    .property(savedProperty)
                    .listRoom(new ArrayList<>())
                    .build();

            when(propertyRepository.save(any(Property.class))).thenReturn(savedProperty);
            when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor("HOT-NEW-001", 1))
                    .thenReturn(new ArrayList<>());
            when(roomTypeRepository.save(any(RoomType.class))).thenReturn(savedRoomType);
            when(roomRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

            PropertyResponseDTO result = propertyRestService.createPropertyWithRoomType(createRequest);

            assertNotNull(result);
        }
    }

    @Test
    @DisplayName("✅ Get Next Room Number For Floor - Existing Rooms")
    void testGetNextRoomNumberForFloor_ExistingRooms() {
        Room existingRoom = Room.builder()
                .roomId("HOT-ABC-001-105")
                .name("105")
                .roomType(testRoomType)
                .build();

        when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor("HOT-ABC-001", 1))
                .thenReturn(Arrays.asList(existingRoom));

        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            CreateRoomTypeRequestDTO roomTypeDto = CreateRoomTypeRequestDTO.builder()
                    .name("Standard")
                    .floor(1)
                    .price(300000)
                    .capacity(1)
                    .facility("AC")
                    .description("Standard room")
                    .unit(1)
                    .build();

            CreatePropertyRequestDTO createRequest = CreatePropertyRequestDTO.builder()
                    .propertyName("Test Hotel")
                    .type(1)
                    .address("Test Address")
                    .province(31)
                    .description("Test")
                    .ownerName("Test Owner")
                    .ownerId(ownerId)
                    .roomTypes(Arrays.asList(roomTypeDto))
                    .build();

            Property savedProperty = Property.builder()
                    .propertyId("HOT-ABC-001")
                    .propertyName("Test Hotel")
                    .type(1)
                    .activeStatus(1)
                    .listRoomType(new ArrayList<>())
                    .build();

            RoomType savedRoomType = RoomType.builder()
                    .roomTypeId("002-Standard-1")
                    .name("Standard")
                    .price(300000)
                    .property(savedProperty)
                    .listRoom(new ArrayList<>())
                    .build();

            when(propertyRepository.save(any(Property.class))).thenReturn(savedProperty);
            when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor("HOT-ABC-001", 1))
                    .thenReturn(Arrays.asList(existingRoom));
            when(roomTypeRepository.save(any(RoomType.class))).thenReturn(savedRoomType);
            when(roomRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

            PropertyResponseDTO result = propertyRestService.createPropertyWithRoomType(createRequest);

            assertNotNull(result);
        }
    }

    // ========== HAS ACTIVE BOOKINGS TESTS ==========

    @Test
    @DisplayName("✅ Has Active Bookings - No Bookings")
    void testHasActiveBookings_NoBookings() {
        when(accommodationBookingRepository.findAll()).thenReturn(new ArrayList<>());

        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));

            PropertyResponseDTO result = propertyRestService.deletePropertyById("HOT-ABC-001");

            assertNotNull(result);
        }
    }

    @Test
    @DisplayName("❌ Has Active Bookings - Active Booking Exists")
    void testHasActiveBookings_ActiveBookingExists() {
        AccommodationBooking activeBooking = AccommodationBooking.builder()
                .bookingId("BOOK-ACTIVE")
                .room(testRoom)
                .status(1) // Active
                .checkOutDate(LocalDateTime.now().plusDays(10))
                .build();

        when(accommodationBookingRepository.findAll()).thenReturn(Arrays.asList(activeBooking));

        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));

            assertThrows(RuntimeException.class, () -> 
                propertyRestService.deletePropertyById("HOT-ABC-001"));
        }
    }

    @Test
    @DisplayName("✅ Has Active Bookings - Past Check-Out")
    void testHasActiveBookings_PastCheckOut() {
        AccommodationBooking pastBooking = AccommodationBooking.builder()
                .bookingId("BOOK-PAST")
                .room(testRoom)
                .status(1)
                .checkOutDate(LocalDateTime.now().minusDays(5)) // Past
                .build();

        when(accommodationBookingRepository.findAll()).thenReturn(Arrays.asList(pastBooking));

        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));

            PropertyResponseDTO result = propertyRestService.deletePropertyById("HOT-ABC-001");

            assertNotNull(result);
        }
    }

    @Test
    @DisplayName("✅ Has Active Bookings - Cancelled Status Ignored")
    void testHasActiveBookings_CancelledStatusIgnored() {
        AccommodationBooking cancelledBooking = AccommodationBooking.builder()
                .bookingId("BOOK-CANCELLED")
                .room(testRoom)
                .status(2) // Cancelled - should be ignored
                .checkOutDate(LocalDateTime.now().plusDays(10))
                .build();

        when(accommodationBookingRepository.findAll()).thenReturn(Arrays.asList(cancelledBooking));

        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));

            PropertyResponseDTO result = propertyRestService.deletePropertyById("HOT-ABC-001");

            assertNotNull(result);
        }
    }

    // ========== UPDATE PROPERTY ADDITIONAL TESTS ==========

    @Test
    @DisplayName("✅ Update Property - By Owner")
    void testUpdatePropertyWithRoomType_ByOwner() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(ownerId);

            UpdateRoomTypeRequestDTO roomTypeDto = UpdateRoomTypeRequestDTO.builder()
                    .roomTypeId("001-Deluxe-1")
                    .price(600000)
                    .description("Updated deluxe room")
                    .capacity(3)
                    .facility("AC, TV, WiFi, Balcony")
                    .build();

            UpdatePropertyRequestDTO updateRequest = UpdatePropertyRequestDTO.builder()
                    .propertyId("HOT-ABC-001")
                    .propertyName("Updated Hotel")
                    .address("789 Updated Street")
                    .description("An updated hotel")
                    .propertyType(1)
                    .province(32)
                    .roomTypes(Arrays.asList(roomTypeDto))
                    .build();

            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));
            when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);
            when(roomTypeRepository.save(any(RoomType.class))).thenReturn(testRoomType);

            PropertyResponseDTO result = propertyRestService.updatePropertyWithRoomType(updateRequest);

            assertNotNull(result);
            verify(propertyRepository).save(any(Property.class));
        }
    }

    @Test
    @DisplayName("✅ Get Province Name By Code")
    void testGetProvinceNameByCode() {
        String result = propertyRestService.getProvinceNameByCode("31");

        assertNotNull(result);
        assertEquals("DKI Jakarta", result);
    }

    @Test
    @DisplayName("✅ Get Province Name By Code - Unknown")
    void testGetProvinceNameByCode_Unknown() {
        String result = propertyRestService.getProvinceNameByCode("99");

        assertNotNull(result);
        assertEquals("Unknown Province", result);
    }

    @Test
    @DisplayName("✅ Count Available Rooms")
    void testCountAvailableRooms() {
        when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));

        PropertyDetailResponseDTO result = propertyRestService.getPropertyById("HOT-ABC-001");

        assertNotNull(result);
        assertEquals(1, result.getTotalRoom()); // 1 room in testProperty
    }

    @Test
    @DisplayName("✅ Delete Property - With Null Room List")
    void testDeletePropertyById_WithNullRoomList() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            testProperty.setListRoomType(null);

            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));
            when(accommodationBookingRepository.findAll()).thenReturn(new ArrayList<>());

            PropertyResponseDTO result = propertyRestService.deletePropertyById("HOT-ABC-001");

            assertNull(result);
        }
    }

    @Test
    @DisplayName("✅ Delete Property - By Owner")
    void testDeletePropertyById_ByOwner() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(ownerId);

            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));
            when(accommodationBookingRepository.findAll()).thenReturn(new ArrayList<>());

            PropertyResponseDTO result = propertyRestService.deletePropertyById("HOT-ABC-001");

            assertNotNull(result);
        }
    }

    @Test
    @DisplayName("❌ Delete Property - Access Denied (Not Owner)")
    void testDeletePropertyById_AccessDenied() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(UUID.randomUUID());

            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));

            assertThrows(RuntimeException.class, () -> 
                propertyRestService.deletePropertyById("HOT-ABC-001"));
        }
    }

    @Test
    @DisplayName("✅ Get Property By Search - By Owner")
    void testGetPropertyBySearch_ByOwner() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(ownerId);

            when(propertyRepository.findPropertyBySearch("Hotel")).thenReturn(Arrays.asList(testProperty));
            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));

            List<PropertyResponseDTO> result = propertyRestService.getPropertyBySearch("Hotel");

            assertNotNull(result);
            assertEquals(1, result.size());
        }
    }

    @Test
    @DisplayName("✅ Get Property By Type - By Owner")
    void testGetPropertyByType_ByOwner() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(ownerId);

            when(propertyRepository.findByType(1)).thenReturn(Arrays.asList(testProperty));
            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));

            List<PropertyResponseDTO> result = propertyRestService.getPropertyByType(1);

            assertNotNull(result);
            assertEquals(1, result.size());
        }
    }

    @Test
    @DisplayName("✅ Get Property By Status - By Owner")
    void testGetPropertyByStatus_ByOwner() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(ownerId);

            when(propertyRepository.findByActiveStatus(1)).thenReturn(Arrays.asList(testProperty));
            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));

            List<PropertyResponseDTO> result = propertyRestService.getPropertyByStatus(1);

            assertNotNull(result);
            assertEquals(1, result.size());
        }
    }

    @Test
    @DisplayName("✅ Get Property By Type And Status - By Owner")
    void testGetPropertyByTypeAndActiveStatus_ByOwner() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(ownerId);

            when(propertyRepository.findByTypeAndActiveStatus(1, 1)).thenReturn(Arrays.asList(testProperty));
            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));

            List<PropertyResponseDTO> result = propertyRestService.getPropertyByTypeAndActiveStatus(1, 1);

            assertNotNull(result);
            assertEquals(1, result.size());
        }
    }

    @Test
    @DisplayName("✅ Get Property By Province - Owner No Results")
    void testGetPropertyByProvince_ByOwner_EmptyResult() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(UUID.randomUUID()); // Different owner

            when(propertyRepository.findByProvince(31)).thenReturn(Arrays.asList(testProperty));
            when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));

            List<PropertyResponseDTO> result = propertyRestService.getPropertyByProvince(31);

            assertNull(result); // No results for this owner
        }
    }

    @Test
    @DisplayName("✅ Get All Properties - Owner No Results")
    void testGetAllProperty_ByOwner_EmptyResult() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(UUID.randomUUID()); // Different owner

            when(propertyRepository.findByOwnerId(any(UUID.class))).thenReturn(new ArrayList<>());

            List<PropertyResponseDTO> result = propertyRestService.getAllProperty();

            assertNull(result);
        }
    }

    @Test
    @DisplayName("✅ Total Property - Zero Properties")
    void testTotalProperty_Zero() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);

            when(propertyRepository.findAll()).thenReturn(new ArrayList<>());

            int result = propertyRestService.totalProperty();

            assertEquals(0, result);
        }
    }

    @Test
    @DisplayName("✅ Dates Overlap - Exact Same Dates")
    void testDatesOverlap_ExactSameDates() {
        LocalDate start = LocalDate.now().plusDays(5);
        LocalDate end = LocalDate.now().plusDays(10);

        when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));
        when(roomRepository.saveAll(anyList())).thenReturn(Arrays.asList(testRoom));

        testRoom.setMaintenanceStart(start.atTime(0, 0));
        testRoom.setMaintenanceEnd(end.atTime(23, 59));

        PropertyDetailResponseDTO result = propertyRestService.getPropertyByIdAndRoomByDate(
            "HOT-ABC-001",
            start,
            end
        );

        assertNotNull(result);
        assertEquals(0, result.getRoomTypes().get(0).getRooms().get(0).getStatus());
    }

    // @Test
    // @DisplayName("✅ Dates Overlap - Check-In On Maintenance End")
    // void testDatesOverlap_CheckInOnMaintenanceEnd() {
    //     LocalDate maintenanceEnd = LocalDate.now().plusDays(5);
    //     LocalDate checkIn = maintenanceEnd;
    //     LocalDate checkOut = checkIn.plusDays(2);

    //     when(propertyRepository.findById("HOT-ABC-001")).thenReturn(Optional.of(testProperty));
    //     when(roomRepository.saveAll(anyList())).thenReturn(Arrays.asList(testRoom));

    //     testRoom.setMaintenanceStart(LocalDate.now().plusDays(1).atTime(0, 0));
    //     testRoom.setMaintenanceEnd(maintenanceEnd.atTime(23, 59));

    //     PropertyDetailResponseDTO result = propertyRestService.getPropertyByIdAndRoomByDate(
    //         "HOT-ABC-001",
    //         checkIn,
    //         checkOut
    //     );

    //     assertNotNull(result);
    //     // Room not available because overlap at boundary
    //     assertEquals(0, result.getRoomTypes().get(0).getRooms().get(0).getStatus());
    // }
}