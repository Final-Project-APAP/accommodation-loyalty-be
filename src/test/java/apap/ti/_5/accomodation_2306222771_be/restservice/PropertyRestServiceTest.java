package apap.ti._5.accomodation_2306222771_be.restservice;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.property.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.roomtype.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.property.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.province.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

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

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private PropertyRestServiceImpl propertyRestService;

    private Property testProperty;
    private RoomType testRoomType;
    private Room testRoom;
    private AccommodationBooking testBooking;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Create very simple objects without circular references for general use
        testProperty = new Property();
        testProperty.setPropertyId("HOT-ABC123-001");
        testProperty.setPropertyName("Test Hotel");
        testProperty.setType(1);
        testProperty.setAddress("Test Address");
        testProperty.setProvince(31);
        testProperty.setDescription("Test Description");
        testProperty.setTotalRoom(5);
        testProperty.setActiveStatus(1);
        testProperty.setIncome(0);
        testProperty.setOwnerName("Test Owner");
        testProperty.setOwnerId(UUID.randomUUID());
        testProperty.setCreatedDate(LocalDateTime.now().minusDays(30));
        testProperty.setUpdatedDate(LocalDateTime.now().minusDays(30));
        testProperty.setListRoomType(new ArrayList<>());

        testRoomType = new RoomType();
        testRoomType.setRoomTypeId("001-Deluxe-1");
        testRoomType.setName("Deluxe");
        testRoomType.setPrice(500000);
        testRoomType.setDescription("Deluxe Room Description");
        testRoomType.setCapacity(2);
        testRoomType.setFacility("AC, TV, WiFi");
        testRoomType.setFloor(1);
        testRoomType.setListRoom(new ArrayList<>());
        testRoomType.setCreatedDate(LocalDateTime.now().minusDays(30));
        testRoomType.setUpdatedDate(LocalDateTime.now().minusDays(30));
        // Don't set property reference to avoid circular reference

        testRoom = new Room();
        testRoom.setRoomId("HOT-ABC123-001-101");
        testRoom.setName("101");
        testRoom.setAvailabilityStatus(1);
        testRoom.setActiveRoom(1);
        testRoom.setMaintenanceStart(LocalDateTime.now().minusDays(1));
        testRoom.setMaintenanceEnd(LocalDateTime.now().minusDays(1));
        testRoom.setListAccommodationBooking(new ArrayList<>());
        testRoom.setCreatedDate(LocalDateTime.now().minusDays(30));
        testRoom.setUpdatedDate(LocalDateTime.now().minusDays(30));
        // Don't set roomType reference to avoid circular reference

        testBooking = new AccommodationBooking();
        testBooking.setBookingId("BOOK-001");
        testBooking.setCheckInDate(LocalDateTime.now().plusDays(5));
        testBooking.setCheckOutDate(LocalDateTime.now().plusDays(7));
        testBooking.setStatus(1);
        // Don't set room reference to avoid circular reference

        // Only add to collections without setting back references
        testProperty.getListRoomType().add(testRoomType);
        testRoomType.getListRoom().add(testRoom);
        testRoom.getListAccommodationBooking().add(testBooking);
    }

    @Test
    void testGetAllProperty() {
        List<Property> properties = Arrays.asList(testProperty);
        when(propertyRepository.findAll()).thenReturn(properties);

        List<PropertyResponseDTO> result = propertyRestService.getAllProperty();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("HOT-ABC123-001", result.get(0).getPropertyId());
        assertEquals("Test Hotel", result.get(0).getName());
        verify(propertyRepository).findAll();
    }

    @Test
    void testGetAllProperty_Empty() {
        when(propertyRepository.findAll()).thenReturn(new ArrayList<>());

        List<PropertyResponseDTO> result = propertyRestService.getAllProperty();

        assertNull(result);
        verify(propertyRepository).findAll();
    }

    @Test
    void testTotalProperty() {
        List<Property> properties = Arrays.asList(testProperty);
        when(propertyRepository.findAll()).thenReturn(properties);

        int result = propertyRestService.totalProperty();

        assertEquals(1, result);
        verify(propertyRepository).findAll();
    }

    @Test
    void testTotalProperty_Empty() {
        when(propertyRepository.findAll()).thenReturn(new ArrayList<>());

        int result = propertyRestService.totalProperty();

        assertEquals(0, result);
        verify(propertyRepository).findAll();
    }

    @Test
    void testConvertToDto() {
        PropertyResponseDTO result = propertyRestService.convertToDto(testProperty);

        assertNotNull(result);
        assertEquals("HOT-ABC123-001", result.getPropertyId());
        assertEquals("Test Hotel", result.getName());
        assertEquals(1, result.getType());
        assertEquals(1, result.getActiveStatus());
        assertEquals(5, result.getTotalRoom());
    }

    @Test
    void testGetPropertyByType() {
        List<Property> properties = Arrays.asList(testProperty);
        when(propertyRepository.findByType(1)).thenReturn(properties);

        List<PropertyResponseDTO> result = propertyRestService.getPropertyByType(1);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("HOT-ABC123-001", result.get(0).getPropertyId());
        verify(propertyRepository).findByType(1);
    }

    @Test
    void testGetPropertyByType_Empty() {
        when(propertyRepository.findByType(1)).thenReturn(new ArrayList<>());

        List<PropertyResponseDTO> result = propertyRestService.getPropertyByType(1);

        assertNull(result);
        verify(propertyRepository).findByType(1);
    }

    @Test
    void testGetPropertyByStatus() {
        List<Property> properties = Arrays.asList(testProperty);
        when(propertyRepository.findByActiveStatus(1)).thenReturn(properties);

        List<PropertyResponseDTO> result = propertyRestService.getPropertyByStatus(1);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("HOT-ABC123-001", result.get(0).getPropertyId());
        verify(propertyRepository).findByActiveStatus(1);
    }

    @Test
    void testGetPropertyByTypeAndActiveStatus() {
        List<Property> properties = Arrays.asList(testProperty);
        when(propertyRepository.findByTypeAndActiveStatus(1, 1)).thenReturn(properties);

        List<PropertyResponseDTO> result = propertyRestService.getPropertyByTypeAndActiveStatus(1, 1);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("HOT-ABC123-001", result.get(0).getPropertyId());
        verify(propertyRepository).findByTypeAndActiveStatus(1, 1);
    }

    @Test
    void testGetPropertyById() {
        when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));

        PropertyDetailResponseDTO result = propertyRestService.getPropertyById("HOT-ABC123-001");

        assertNotNull(result);
        assertEquals("HOT-ABC123-001", result.getPropertyId());
        assertEquals("Test Hotel", result.getPropertyName());
        assertEquals(1, result.getRoomTypes().size());
        verify(propertyRepository).findById("HOT-ABC123-001");
    }

    @Test
    void testGetPropertyById_NotFound() {
        when(propertyRepository.findById("NONEXISTENT")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> 
            propertyRestService.getPropertyById("NONEXISTENT"));
        
        verify(propertyRepository).findById("NONEXISTENT");
    }

    @Test
    void testCreatePropertyWithRoomType() {
        CreateRoomTypeRequestDTO roomTypeRequest = CreateRoomTypeRequestDTO.builder()
                .name("Standard")
                .price(300000)
                .description("Standard Room")
                .capacity(2)
                .facility("AC, TV")
                .floor(1)
                .unit(3)
                .build();

        CreatePropertyRequestDTO request = CreatePropertyRequestDTO.builder()
                .propertyName("New Hotel")
                .type(1)
                .address("New Address")
                .province(31)
                .description("New Description")
                .ownerName("New Owner")
                .ownerId(UUID.randomUUID())
                .roomTypes(Arrays.asList(roomTypeRequest))
                .build();

        when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);
        when(roomTypeRepository.save(any(RoomType.class))).thenReturn(testRoomType);
        when(roomRepository.saveAll(any())).thenReturn(Arrays.asList(testRoom));

        PropertyResponseDTO result = propertyRestService.createPropertyWithRoomType(request);

        assertNotNull(result);
        assertEquals("HOT-ABC123-001", result.getPropertyId());
        verify(propertyRepository).save(any(Property.class));
        verify(roomTypeRepository).save(any(RoomType.class));
        verify(roomRepository).saveAll(any());
    }

    @Test
    void testUpdatePropertyWithRoomType() {
        UpdateRoomTypeRequestDTO roomTypeRequest = UpdateRoomTypeRequestDTO.builder()
                .roomTypeId("001-Deluxe-1")
                .price(600000)
                .description("Updated Description")
                .capacity(3)
                .facility("AC, TV, Mini Bar")
                .build();

        UpdatePropertyRequestDTO request = UpdatePropertyRequestDTO.builder()
                .propertyId("HOT-ABC123-001")
                .propertyName("Updated Hotel")
                .address("Updated Address")
                .description("Updated Description")
                .roomTypes(Arrays.asList(roomTypeRequest))
                .build();

        when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));
        when(roomTypeRepository.findById("001-Deluxe-1")).thenReturn(Optional.of(testRoomType));
        when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);
        when(roomTypeRepository.save(any(RoomType.class))).thenReturn(testRoomType);

        PropertyResponseDTO result = propertyRestService.updatePropertyWithRoomType(request);

        assertNotNull(result);
        assertEquals("HOT-ABC123-001", result.getPropertyId());
        verify(propertyRepository).findById("HOT-ABC123-001");
        verify(roomTypeRepository).findById("001-Deluxe-1");
        verify(propertyRepository).save(any(Property.class));
        verify(roomTypeRepository).save(any(RoomType.class));
    }

    @Test
    void testUpdatePropertyWithRoomType_PropertyNotFound() {
        UpdatePropertyRequestDTO request = UpdatePropertyRequestDTO.builder()
                .propertyId("NONEXISTENT")
                .build();

        when(propertyRepository.findById("NONEXISTENT")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> 
            propertyRestService.updatePropertyWithRoomType(request));
        
        verify(propertyRepository).findById("NONEXISTENT");
    }

    @Test
    void testUpdatePropertyWithRoomType_PropertyNotActive() {
        testProperty.setActiveStatus(0);

        UpdatePropertyRequestDTO request = UpdatePropertyRequestDTO.builder()
                .propertyId("HOT-ABC123-001")
                .build();

        when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));

        assertThrows(RuntimeException.class, () -> 
            propertyRestService.updatePropertyWithRoomType(request));
        
        verify(propertyRepository).findById("HOT-ABC123-001");
    }

    @Test
    void testDeletePropertyById() {
        // Use mock objects instead of real objects to avoid circular reference
        Property mockProperty = mock(Property.class);
        when(mockProperty.getPropertyId()).thenReturn("HOT-ABC123-001");
        when(mockProperty.getPropertyName()).thenReturn("Test Hotel");
        when(mockProperty.getType()).thenReturn(1);
        when(mockProperty.getActiveStatus()).thenReturn(1);
        when(mockProperty.getListRoomType()).thenReturn(new ArrayList<>());

        when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(mockProperty));
        when(accommodationBookingRepository.findAll()).thenReturn(new ArrayList<>());

        PropertyResponseDTO result = propertyRestService.deletePropertyById("HOT-ABC123-001");

        assertNotNull(result);
        verify(propertyRepository).findById("HOT-ABC123-001");
    }

    @Test
    void testDeletePropertyById_WithActiveBookings() {
        AccommodationBooking activeBooking = new AccommodationBooking();
        activeBooking.setBookingId("BOOK-001");
        activeBooking.setStatus(1); // Active
        activeBooking.setCheckInDate(LocalDateTime.now().plusDays(1));
        activeBooking.setCheckOutDate(LocalDateTime.now().plusDays(3));

        Property targetProperty = new Property();
        targetProperty.setPropertyId("HOT-ABC123-001");
        targetProperty.setPropertyName("Test Hotel");
        targetProperty.setActiveStatus(1);

        RoomType roomType = new RoomType();
        roomType.setRoomTypeId("001-Deluxe-1");
        roomType.setName("Deluxe");
        roomType.setProperty(targetProperty);

        Room room = new Room();
        room.setRoomId("HOT-ABC123-001-101");
        room.setName("101");
        room.setActiveRoom(1);
        room.setAvailabilityStatus(1);
        room.setRoomType(roomType);
        room.setMaintenanceStart(LocalDateTime.now().minusDays(1));
        room.setMaintenanceEnd(LocalDateTime.now().minusDays(1));
        room.setListAccommodationBooking(new ArrayList<>());

        activeBooking.setRoom(room);

        when(accommodationBookingRepository.findAll()).thenReturn(Arrays.asList(activeBooking));

        assertThrows(RuntimeException.class, () -> 
            propertyRestService.deletePropertyById("HOT-ABC123-001"));
        
        verify(accommodationBookingRepository).findAll();
    }

    @Test
    void testDeletePropertyById_PropertyNotFound() {
        when(propertyRepository.findById("NONEXISTENT")).thenReturn(Optional.empty());
        when(accommodationBookingRepository.findAll()).thenReturn(new ArrayList<>());

        assertThrows(RuntimeException.class, () -> 
            propertyRestService.deletePropertyById("NONEXISTENT"));
        
        verify(propertyRepository).findById("NONEXISTENT");
    }

    @Test
    void testDeletePropertyById_PropertyNotActive() {
        Property mockProperty = mock(Property.class);
        when(mockProperty.getActiveStatus()).thenReturn(0); // Inactive
        
        when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(mockProperty));
        when(accommodationBookingRepository.findAll()).thenReturn(new ArrayList<>());

        assertThrows(RuntimeException.class, () -> 
            propertyRestService.deletePropertyById("HOT-ABC123-001"));
        
        verify(propertyRepository).findById("HOT-ABC123-001");
    }

    @Test
    void testDeletePropertyById_WithNullRoomTypes() {
        Property mockProperty = mock(Property.class);
        when(mockProperty.getPropertyId()).thenReturn("HOT-ABC123-001");
        when(mockProperty.getPropertyName()).thenReturn("Test Hotel");
        when(mockProperty.getType()).thenReturn(1);
        when(mockProperty.getActiveStatus()).thenReturn(1);
        when(mockProperty.getListRoomType()).thenReturn(null); // Null room types
        
        when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(mockProperty));
        when(accommodationBookingRepository.findAll()).thenReturn(new ArrayList<>());

        PropertyResponseDTO result = propertyRestService.deletePropertyById("HOT-ABC123-001");

        // Result depends on implementation - might be null or valid DTO
        verify(propertyRepository).findById("HOT-ABC123-001");
    }

    @Test
    void testCreatePropertyWithRoomType_MultipleRoomTypes() {
        CreateRoomTypeRequestDTO roomType1 = CreateRoomTypeRequestDTO.builder()
                .name("Standard")
                .price(300000)
                .description("Standard Room")
                .capacity(2)
                .facility("AC, TV")
                .floor(1)
                .unit(2)
                .build();

        CreateRoomTypeRequestDTO roomType2 = CreateRoomTypeRequestDTO.builder()
                .name("Deluxe")
                .price(500000)
                .description("Deluxe Room")
                .capacity(3)
                .facility("AC, TV, Mini Bar")
                .floor(2)
                .unit(1)
                .build();

        CreatePropertyRequestDTO request = CreatePropertyRequestDTO.builder()
                .propertyName("Multi Room Hotel")
                .type(1)
                .address("Multi Address")
                .province(31)
                .description("Multi Description")
                .ownerName("Multi Owner")
                .ownerId(UUID.randomUUID())
                .roomTypes(Arrays.asList(roomType1, roomType2))
                .build();

        when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);
        when(roomTypeRepository.save(any(RoomType.class))).thenReturn(testRoomType);
        when(roomRepository.saveAll(any())).thenReturn(Arrays.asList(testRoom));

        PropertyResponseDTO result = propertyRestService.createPropertyWithRoomType(request);

        assertNotNull(result);
        verify(propertyRepository).save(any(Property.class));
        verify(roomTypeRepository, times(2)).save(any(RoomType.class));
        verify(roomRepository, times(2)).saveAll(any());
    }

    @Test
    void testUpdatePropertyWithRoomType_RoomTypeNotFound() {
        UpdateRoomTypeRequestDTO roomTypeRequest = UpdateRoomTypeRequestDTO.builder()
                .roomTypeId("NONEXISTENT")
                .price(600000)
                .description("Updated Description")
                .capacity(3)
                .facility("AC, TV, Mini Bar")
                .build();

        UpdatePropertyRequestDTO request = UpdatePropertyRequestDTO.builder()
                .propertyId("HOT-ABC123-001")
                .propertyName("Updated Hotel")
                .address("Updated Address")
                .description("Updated Description")
                .roomTypes(Arrays.asList(roomTypeRequest))
                .build();

        when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));
        when(roomTypeRepository.findById("NONEXISTENT")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> 
            propertyRestService.updatePropertyWithRoomType(request));
        
        verify(propertyRepository).findById("HOT-ABC123-001");
        verify(roomTypeRepository).findById("NONEXISTENT");
    }

    @Test
    void testGeneratePropertyId_Hotel() {
        UUID ownerId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        
        String result = propertyRestService.generatePropertyId(1, ownerId);

        assertTrue(result.startsWith("HOT-"));
        assertTrue(result.contains("12D3"));
        assertTrue(result.endsWith("-001"));
    }

    @Test
    void testGeneratePropertyId_Villa() {
        UUID ownerId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        
        String result = propertyRestService.generatePropertyId(2, ownerId);

        assertTrue(result.startsWith("VIL-"));
        assertTrue(result.contains("12D3"));
    }

    @Test
    void testGeneratePropertyId_Apartment() {
        UUID ownerId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        
        String result = propertyRestService.generatePropertyId(3, ownerId);

        assertTrue(result.startsWith("APT-"));
        assertTrue(result.contains("12D3"));
    }

    @Test
    void testGeneratePropertyId_Other() {
        UUID ownerId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        
        String result = propertyRestService.generatePropertyId(99, ownerId);

        assertTrue(result.startsWith("OTH-"));
        assertTrue(result.contains("12D3"));
    }

    @Test
    void testGenerateRoomTypeId() {
        String result = propertyRestService.generateRoomTypeId(5, "Deluxe", 2);
        assertEquals("005-Deluxe-2", result);
    }

    @Test
    void testGenerateRoomTypeId_HighCounter() {
        String result = propertyRestService.generateRoomTypeId(123, "Presidential", 10);
        assertEquals("123-Presidential-10", result);
    }

    @Test
    void testGenerateRoomName() {
        String result = propertyRestService.generateRoomName(2, 5);
        assertEquals("205", result);
    }

    @Test
    void testGenerateRoomName_DoubleDigitRoom() {
        String result = propertyRestService.generateRoomName(3, 15);
        assertEquals("315", result);
    }

    @Test
    void testGenerateRoomId() {
        String result = propertyRestService.generateRoomId("HOT-ABC123-001", "205");
        assertEquals("HOT-ABC123-001-205", result);
    }

    @Test
    void testGetPropertyCounter() {
        int result = propertyRestService.getPropertyCounter("HOT-ABC123-005");
        assertEquals(5, result);
    }

    @Test
    void testGetPropertyCounter_InvalidFormat() {
        assertThrows(RuntimeException.class, () -> 
            propertyRestService.getPropertyCounter("INVALID"));
    }

    @Test
    void testHasActiveBookings_True() {
        // Create booking with proper room setup
        AccommodationBooking activeBooking = new AccommodationBooking();
        activeBooking.setBookingId("BOOK-001");
        activeBooking.setStatus(1); // Active status
        activeBooking.setCheckInDate(LocalDateTime.now().plusDays(1));
        activeBooking.setCheckOutDate(LocalDateTime.now().plusDays(3));
        
        Property targetProperty = new Property();
        targetProperty.setPropertyId("HOT-ABC123-001");
        targetProperty.setPropertyName("Test Hotel");
        targetProperty.setActiveStatus(1);

        // Create RoomType with Property reference
        RoomType roomType = new RoomType();
        roomType.setRoomTypeId("001-Deluxe-1");
        roomType.setName("Deluxe");
        roomType.setProperty(targetProperty);
        

        Room room = new Room();
        room.setRoomId("HOT-ABC123-001-101");
        room.setName("101");
        room.setActiveRoom(1);
        room.setAvailabilityStatus(1);
        room.setRoomType(roomType); // ✅ Set roomType reference
        room.setMaintenanceStart(LocalDateTime.now().minusDays(1));
        room.setMaintenanceEnd(LocalDateTime.now().minusDays(1));
        room.setListAccommodationBooking(new ArrayList<>());
        
        activeBooking.setRoom(room);

        when(accommodationBookingRepository.findAll()).thenReturn(Arrays.asList(activeBooking));

        boolean result = propertyRestService.hasActiveBookings("HOT-ABC123-001");

        assertTrue(result);
        verify(accommodationBookingRepository).findAll();
    }

    @Test
    void testHasActiveBookings_False() {
        // Create booking with cancelled status
        AccommodationBooking cancelledBooking = new AccommodationBooking();
        cancelledBooking.setBookingId("BOOK-001");
        cancelledBooking.setStatus(2); // Cancelled status
        cancelledBooking.setCheckInDate(LocalDateTime.now().plusDays(1));
        cancelledBooking.setCheckOutDate(LocalDateTime.now().plusDays(3));
        
        Property targetProperty = new Property();
        targetProperty.setPropertyId("HOT-ABC123-001");
        targetProperty.setPropertyName("Test Hotel");
        targetProperty.setActiveStatus(1);
        
        RoomType roomType = new RoomType();
        roomType.setRoomTypeId("001-Deluxe-1");
        roomType.setName("Deluxe");
        roomType.setProperty(targetProperty);
        
        Room room = new Room();
        room.setRoomId("HOT-ABC123-001-101");
        room.setName("101");
        room.setActiveRoom(1);
        room.setAvailabilityStatus(1);
        room.setRoomType(roomType); // ✅ Set roomType reference
        room.setMaintenanceStart(LocalDateTime.now().minusDays(1));
        room.setMaintenanceEnd(LocalDateTime.now().minusDays(1));
        room.setListAccommodationBooking(new ArrayList<>());
        
        // ✅ Set booking-room relationship
        cancelledBooking.setRoom(room);

        when(accommodationBookingRepository.findAll()).thenReturn(Arrays.asList(cancelledBooking));

        boolean result = propertyRestService.hasActiveBookings("HOT-ABC123-001");

        assertFalse(result);
        verify(accommodationBookingRepository).findAll();
    }

    @Test
    void testHasActiveBookings_NoBookings() {
        when(accommodationBookingRepository.findAll()).thenReturn(new ArrayList<>());

        boolean result = propertyRestService.hasActiveBookings("HOT-ABC123-001");

        assertFalse(result);
        verify(accommodationBookingRepository).findAll();
    }

    @Test
    void testHasActiveBookings_DifferentPropertyId() {
        // Create booking for different property
        AccommodationBooking otherPropertyBooking = new AccommodationBooking();
        otherPropertyBooking.setBookingId("BOOK-001");
        otherPropertyBooking.setStatus(1); // Active status
        
        // Create room for different property
        Room simpleRoom = new Room();
        simpleRoom.setRoomId("HOT-XYZ789-101"); // Different property ID
        
        RoomType simpleRoomType = new RoomType();
        simpleRoomType.setRoomTypeId("001-Deluxe-1");
        
        Property differentProperty = new Property();
        differentProperty.setPropertyId("HOT-XYZ789-001"); // Different property ID
        
        simpleRoom.setRoomType(simpleRoomType);
        simpleRoomType.setProperty(differentProperty);
        otherPropertyBooking.setRoom(simpleRoom);

        when(accommodationBookingRepository.findAll()).thenReturn(Arrays.asList(otherPropertyBooking));

        boolean result = propertyRestService.hasActiveBookings("HOT-ABC123-001");

        assertFalse(result); // Should be false because booking is for different property
        verify(accommodationBookingRepository).findAll();
    }

    @Test
    void testGetAllProvinces_Success() {
        String mockResponse = "{\"data\":[{\"code\":\"31\",\"name\":\"DKI Jakarta\"},{\"code\":\"32\",\"name\":\"Jawa Barat\"}]}";

        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("https://wilayah.id/api/provinces.json")).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just(mockResponse));

        List<ProvinceResponseDTO> result = propertyRestService.getAllProvinces();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("31", result.get(0).getCode());
        assertEquals("DKI Jakarta", result.get(0).getName());
    }

    @Test
    void testGetAllProvinces_APIFailure() {
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("https://wilayah.id/api/provinces.json")).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenThrow(new RuntimeException("API Error"));

        List<ProvinceResponseDTO> result = propertyRestService.getAllProvinces();

        assertNotNull(result);
        assertTrue(result.size() > 0);
        // Should return fallback data
        assertTrue(result.stream().anyMatch(p -> p.getCode().equals("31")));
    }

    @Test
    void testGetProvinceNameByCode() {
        String mockResponse = "{\"data\":[{\"code\":\"31\",\"name\":\"DKI Jakarta\"},{\"code\":\"32\",\"name\":\"Jawa Barat\"}]}";

        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("https://wilayah.id/api/provinces.json")).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just(mockResponse));

        String result = propertyRestService.getProvinceNameByCode("31");

        assertEquals("DKI Jakarta", result);
    }

    @Test
    void testGetProvinceNameByCode_NotFound() {
        String mockResponse = "{\"data\":[{\"code\":\"31\",\"name\":\"DKI Jakarta\"}]}";

        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("https://wilayah.id/api/provinces.json")).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just(mockResponse));

        String result = propertyRestService.getProvinceNameByCode("99");

        assertEquals("Unknown Province", result);
    }
}