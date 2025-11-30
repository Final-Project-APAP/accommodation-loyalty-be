package apap.ti._5.accomodation_2306222771_be.restservice;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.roomtype.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.property.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.roomtype.*;
import apap.ti._5.accomodation_2306222771_be.security.jwt.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("RoomTypeRestService Unit Tests")
class RoomTypeRestServiceTest {

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private RoomTypeRepository roomTypeRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private PropertyRestService propertyRestService;

    @InjectMocks
    private RoomTypeRestServiceImpl roomTypeRestService;

    private Property testProperty;
    private RoomType testRoomType;
    private Room testRoom;
    private UUID ownerId;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ownerId = UUID.randomUUID();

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
                .ownerId(ownerId)
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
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
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .build();

        testRoom = Room.builder()
                .roomId("HOT-ABC123-001-101")
                .name("101")
                .availabilityStatus(1)
                .activeRoom(1)
                .maintenanceStart(LocalDateTime.now())
                .maintenanceEnd(LocalDateTime.now())
                .roomType(testRoomType)
                .listAccommodationBooking(new ArrayList<>())
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .build();

        testRoomType.getListRoom().add(testRoom);
        testProperty.getListRoomType().add(testRoomType);
    }

    @Test
    @DisplayName("✅ Get Property Detail For Room Type - Success")
    void testGetPropertyDetailForRoomType() {
        when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));

        PropertyDetailForRoomTypeDTO result = roomTypeRestService.getPropertyDetailForRoomType("HOT-ABC123-001");

        assertNotNull(result);
        assertEquals("HOT-ABC123-001", result.getPropertyId());
        assertEquals("Test Hotel", result.getPropertyName());
        verify(propertyRepository).findById("HOT-ABC123-001");
    }

    @Test
    @DisplayName("❌ Get Property Detail For Room Type - Not Found")
    void testGetPropertyDetailForRoomType_PropertyNotFound() {
        when(propertyRepository.findById("NONEXISTENT")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> 
            roomTypeRestService.getPropertyDetailForRoomType("NONEXISTENT"));
        
        verify(propertyRepository).findById("NONEXISTENT");
    }

    // ✅ FIX: Mock JwtUtils for addRoomTypesToProperty
    @Test
    @DisplayName("✅ Add Room Types To Property - Success")
    void testAddRoomTypesToProperty() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            // ✅ Mock JwtUtils methods
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            CreateRoomTypeRequestDTO roomTypeRequest = CreateRoomTypeRequestDTO.builder()
                    .name("Standard")
                    .price(300000)
                    .description("Standard Room")
                    .capacity(2)
                    .facility("AC, TV")
                    .floor(2)
                    .unit(3)
                    .build();

            AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypes(Arrays.asList(roomTypeRequest))
                    .build();

            // Mock room repository to return empty list (no existing rooms on floor 2)
            when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor("HOT-ABC123-001", 2))
                    .thenReturn(new ArrayList<>());

            when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));
            when(roomTypeRepository.save(any(RoomType.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(roomRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

            List<RoomTypeResponseDTO> result = roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("Standard", result.get(0).getName());
            assertEquals(300000, result.get(0).getPrice());
            assertEquals(3, result.get(0).getUnit());
            
            verify(propertyRepository).findById("HOT-ABC123-001");
            verify(roomTypeRepository).save(any(RoomType.class));
            verify(roomRepository).saveAll(any());
            verify(propertyRepository).save(any(Property.class));
        }
    }

    @Test
    @DisplayName("❌ Add Room Types - Property Not Found")
    void testAddRoomTypesToProperty_PropertyNotFound() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            CreateRoomTypeRequestDTO roomTypeRequest = CreateRoomTypeRequestDTO.builder()
                    .name("Standard")
                    .price(300000)
                    .description("Standard Room")
                    .capacity(2)
                    .facility("AC, TV")
                    .floor(2)
                    .unit(3)
                    .build();

            AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                    .propertyId("NONEXISTENT")
                    .roomTypes(Arrays.asList(roomTypeRequest))
                    .build();

            when(propertyRepository.findById("NONEXISTENT")).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> 
                roomTypeRestService.addRoomTypesToProperty("NONEXISTENT", request));
            
            verify(propertyRepository).findById("NONEXISTENT");
            verify(roomTypeRepository, never()).save(any());
        }
    }

    @Test
    @DisplayName("❌ Add Room Types - Property Not Active")
    void testAddRoomTypesToProperty_PropertyNotActive() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            testProperty.setActiveStatus(0); // Inactive property

            CreateRoomTypeRequestDTO roomTypeRequest = CreateRoomTypeRequestDTO.builder()
                    .name("Standard")
                    .price(300000)
                    .description("Standard Room")
                    .capacity(2)
                    .facility("AC, TV")
                    .floor(2)
                    .unit(3)
                    .build();

            AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypes(Arrays.asList(roomTypeRequest))
                    .build();

            when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));

            assertThrows(RuntimeException.class, () -> 
                roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request));
            
            verify(propertyRepository).findById("HOT-ABC123-001");
            verify(roomTypeRepository, never()).save(any());
        }
    }

    @Test
    @DisplayName("✅ Add Multiple Room Types - Success")
    void testAddRoomTypesToProperty_MultipleRoomTypes() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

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
                    .name("Suite")
                    .price(800000)
                    .description("Suite Room")
                    .capacity(4)
                    .facility("AC, TV, Mini Bar")
                    .floor(3)
                    .unit(1)
                    .build();

            AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypes(Arrays.asList(roomType1, roomType2))
                    .build();

            // Mock room repository for each floor
            when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor("HOT-ABC123-001", 1))
                    .thenReturn(new ArrayList<>());
            when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor("HOT-ABC123-001", 3))
                    .thenReturn(new ArrayList<>());

            when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));
            when(roomTypeRepository.save(any(RoomType.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(roomRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

            List<RoomTypeResponseDTO> result = roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request);

            assertNotNull(result);
            assertEquals(2, result.size());
            
            assertEquals("Standard", result.get(0).getName());
            assertEquals(2, result.get(0).getUnit());
            
            assertEquals("Suite", result.get(1).getName());
            assertEquals(1, result.get(1).getUnit());
            
            verify(propertyRepository).findById("HOT-ABC123-001");
            verify(roomTypeRepository, times(2)).save(any(RoomType.class));
            verify(roomRepository, times(2)).saveAll(any());
            verify(propertyRepository).save(any(Property.class));
        }
    }

    @Test
    @DisplayName("✅ Add Room Types With Large Unit Number")
    void testAddRoomTypesToProperty_LargeUnitNumber() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            CreateRoomTypeRequestDTO roomTypeRequest = CreateRoomTypeRequestDTO.builder()
                    .name("Economy")
                    .price(200000)
                    .description("Economy Room")
                    .capacity(1)
                    .facility("AC")
                    .floor(1)
                    .unit(5)
                    .build();

            AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypes(Arrays.asList(roomTypeRequest))
                    .build();

            when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor("HOT-ABC123-001", 1))
                    .thenReturn(new ArrayList<>());

            when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));
            when(roomTypeRepository.save(any(RoomType.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(roomRepository.saveAll(any())).thenAnswer(invocation -> {
                List<Room> rooms = invocation.getArgument(0);
                assertEquals(5, rooms.size()); // Verify 5 rooms created
                return rooms;
            });
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

            List<RoomTypeResponseDTO> result = roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(5, result.get(0).getUnit());
            
            verify(roomRepository).saveAll(argThat(rooms -> 
                ((List<Room>) rooms).size() == 5));
        }
    }

    @Test
    @DisplayName("❌ Add Room Types - Access Denied")
    void testAddRoomTypesToProperty_AccessDenied() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(false);

            CreateRoomTypeRequestDTO roomTypeRequest = CreateRoomTypeRequestDTO.builder()
                    .name("Standard")
                    .price(300000)
                    .description("Standard Room")
                    .capacity(2)
                    .facility("AC, TV")
                    .floor(2)
                    .unit(3)
                    .build();

            AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypes(Arrays.asList(roomTypeRequest))
                    .build();

            assertThrows(RuntimeException.class, () -> 
                roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request));
            
            verify(propertyRepository, never()).findById(any());
        }
    }

    @Test
    @DisplayName("✅ Get Property Counter")
    void testGetPropertyCounter() {
        int result = roomTypeRestService.getPropertyCounter("HOT-ABC123-005");
        assertEquals(5, result);
    }

    @Test
    @DisplayName("❌ Get Property Counter - Invalid Format")
    void testGetPropertyCounter_InvalidFormat() {
        assertThrows(RuntimeException.class, () -> 
            roomTypeRestService.getPropertyCounter("INVALID"));
    }

    @Test
    @DisplayName("❌ Get Property Counter - Non-Numeric Counter")
    void testGetPropertyCounter_NonNumericCounter() {
        assertThrows(RuntimeException.class, () -> 
            roomTypeRestService.getPropertyCounter("HOT-ABC123-ABC"));
    }

    // ========== GET ROOM TYPES BY PROPERTY ==========

    @Test
    @DisplayName("✅ Get Room Types By Property - Success")
    void testGetRoomTypesByProperty_Success() {
        when(roomTypeRepository.findByPropertyPropertyId("HOT-ABC123-001"))
                .thenReturn(Arrays.asList(testRoomType));

        List<RoomTypeResponseDTO> result = roomTypeRestService.getRoomTypesByProperty("HOT-ABC123-001");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Deluxe", result.get(0).getName());
        assertEquals(500000, result.get(0).getPrice());
        assertEquals(2, result.get(0).getCapacity());
        assertEquals("AC, TV, WiFi", result.get(0).getFacility());
        assertEquals(1, result.get(0).getFloor());
        assertEquals("HOT-ABC123-001", result.get(0).getPropertyId());
        
        verify(roomTypeRepository).findByPropertyPropertyId("HOT-ABC123-001");
    }

    @Test
    @DisplayName("✅ Get Room Types By Property - Multiple Room Types")
    void testGetRoomTypesByProperty_MultipleRoomTypes() {
        RoomType roomType2 = RoomType.builder()
                .roomTypeId("002-Standard-1")
                .name("Standard")
                .price(300000)
                .description("Standard Room Description")
                .capacity(2)
                .facility("AC")
                .floor(2)
                .property(testProperty)
                .listRoom(new ArrayList<>())
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .build();

        when(roomTypeRepository.findByPropertyPropertyId("HOT-ABC123-001"))
                .thenReturn(Arrays.asList(testRoomType, roomType2));

        List<RoomTypeResponseDTO> result = roomTypeRestService.getRoomTypesByProperty("HOT-ABC123-001");

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Deluxe", result.get(0).getName());
        assertEquals("Standard", result.get(1).getName());
        
        verify(roomTypeRepository).findByPropertyPropertyId("HOT-ABC123-001");
    }

    @Test
    @DisplayName("✅ Get Room Types By Property - Empty List")
    void testGetRoomTypesByProperty_EmptyList() {
        when(roomTypeRepository.findByPropertyPropertyId("HOT-ABC123-001"))
                .thenReturn(new ArrayList<>());

        List<RoomTypeResponseDTO> result = roomTypeRestService.getRoomTypesByProperty("HOT-ABC123-001");

        assertNotNull(result);
        assertEquals(0, result.size());
        
        verify(roomTypeRepository).findByPropertyPropertyId("HOT-ABC123-001");
    }

    // ========== AUTHORIZATION TESTS ==========

    @Test
    @DisplayName("✅ Add Room Types - By Owner")
    void testAddRoomTypesToProperty_ByOwner() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(ownerId);

            CreateRoomTypeRequestDTO roomTypeRequest = CreateRoomTypeRequestDTO.builder()
                    .name("Standard")
                    .price(300000)
                    .description("Standard Room")
                    .capacity(2)
                    .facility("AC, TV")
                    .floor(2)
                    .unit(3)
                    .build();

            AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypes(Arrays.asList(roomTypeRequest))
                    .build();

            when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));
            when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor("HOT-ABC123-001", 2))
                    .thenReturn(new ArrayList<>());
            when(roomTypeRepository.save(any(RoomType.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(roomRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

            List<RoomTypeResponseDTO> result = roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request);

            assertNotNull(result);
            assertEquals(1, result.size());
            verify(propertyRepository).findById("HOT-ABC123-001");
        }
    }

    @Test
    @DisplayName("❌ Add Room Types - Owner Not Property Owner")
    void testAddRoomTypesToProperty_OwnerNotPropertyOwner() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isAccommodationOwner).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(UUID.randomUUID()); // Different owner

            CreateRoomTypeRequestDTO roomTypeRequest = CreateRoomTypeRequestDTO.builder()
                    .name("Standard")
                    .price(300000)
                    .description("Standard Room")
                    .capacity(2)
                    .facility("AC, TV")
                    .floor(2)
                    .unit(3)
                    .build();

            AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypes(Arrays.asList(roomTypeRequest))
                    .build();

            when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));

            assertThrows(RuntimeException.class, () -> 
                roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request));
            
            verify(propertyRepository).findById("HOT-ABC123-001");
            verify(roomTypeRepository, never()).save(any());
        }
    }

    // ========== EMPTY/NULL REQUEST TESTS ==========

    @Test
    @DisplayName("❌ Add Room Types - Empty Room Types List")
    void testAddRoomTypesToProperty_EmptyRoomTypesList() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypes(new ArrayList<>()) // Empty list
                    .build();

            when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));

            assertThrows(RuntimeException.class, () -> 
                roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request));
            
            verify(propertyRepository).findById("HOT-ABC123-001");
            verify(roomTypeRepository, never()).save(any());
        }
    }

    @Test
    @DisplayName("❌ Add Room Types - Null Room Types List")
    void testAddRoomTypesToProperty_NullRoomTypesList() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypes(null) // Null list
                    .build();

            when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));

            assertThrows(RuntimeException.class, () -> 
                roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request));
            
            verify(propertyRepository).findById("HOT-ABC123-001");
            verify(roomTypeRepository, never()).save(any());
        }
    }

    @Test
    @DisplayName("✅ Add Room Types - Same Name Different Floor (Allowed)")
    void testAddRoomTypesToProperty_SameNameDifferentFloor() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            CreateRoomTypeRequestDTO roomTypeRequest = CreateRoomTypeRequestDTO.builder()
                    .name("Deluxe") // Same name
                    .price(500000)
                    .description("Deluxe Room")
                    .capacity(2)
                    .facility("AC, TV, WiFi")
                    .floor(2) // Different floor
                    .unit(2)
                    .build();

            AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypes(Arrays.asList(roomTypeRequest))
                    .build();

            when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));
            when(roomTypeRepository.findByPropertyPropertyId("HOT-ABC123-001"))
                    .thenReturn(Arrays.asList(testRoomType)); // Floor 1
            when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor("HOT-ABC123-001", 2))
                    .thenReturn(new ArrayList<>());
            when(roomTypeRepository.save(any(RoomType.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(roomRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

            List<RoomTypeResponseDTO> result = roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request);

            assertNotNull(result);
            assertEquals(1, result.size());
            verify(roomTypeRepository).save(any(RoomType.class));
        }
    }

    @Test
    @DisplayName("✅ Add Room Types - Different Name Same Floor (Allowed)")
    void testAddRoomTypesToProperty_DifferentNameSameFloor() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            CreateRoomTypeRequestDTO roomTypeRequest = CreateRoomTypeRequestDTO.builder()
                    .name("Standard") // Different name
                    .price(300000)
                    .description("Standard Room")
                    .capacity(1)
                    .facility("AC")
                    .floor(1) // Same floor
                    .unit(3)
                    .build();

            AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypes(Arrays.asList(roomTypeRequest))
                    .build();

            when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));
            when(roomTypeRepository.findByPropertyPropertyId("HOT-ABC123-001"))
                    .thenReturn(Arrays.asList(testRoomType)); // Deluxe on floor 1
            when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor("HOT-ABC123-001", 1))
                    .thenReturn(Arrays.asList(testRoom));
            when(roomTypeRepository.save(any(RoomType.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(roomRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

            List<RoomTypeResponseDTO> result = roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("Standard", result.get(0).getName());
            verify(roomTypeRepository).save(any(RoomType.class));
        }
    }

    // ========== NEXT ROOM NUMBER TESTS ==========

    @Test
    @DisplayName("✅ Get Next Room Number - First Room on Floor")
    void testAddRoomTypesToProperty_FirstRoomOnFloor() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            CreateRoomTypeRequestDTO roomTypeRequest = CreateRoomTypeRequestDTO.builder()
                    .name("Economy")
                    .price(200000)
                    .description("Economy Room")
                    .capacity(1)
                    .facility("AC")
                    .floor(2)
                    .unit(1)
                    .build();

            AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypes(Arrays.asList(roomTypeRequest))
                    .build();

            when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));
            when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor("HOT-ABC123-001", 2))
                    .thenReturn(new ArrayList<>()); // No rooms on floor 2 yet
            when(roomTypeRepository.save(any(RoomType.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(roomRepository.saveAll(any())).thenAnswer(invocation -> {
                List<Room> rooms = invocation.getArgument(0);
                assertEquals(1, rooms.size());
                assertEquals("201", rooms.get(0).getName()); // First room: 2*100 + 1
                return rooms;
            });
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

            List<RoomTypeResponseDTO> result = roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request);

            assertNotNull(result);
            assertEquals(1, result.size());
        }
    }

    @Test
    @DisplayName("✅ Get Next Room Number - With Existing Rooms on Floor")
    void testAddRoomTypesToProperty_WithExistingRoomsOnFloor() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            // Existing room on floor 1
            Room existingRoom = Room.builder()
                    .roomId("HOT-ABC123-001-105")
                    .name("105")
                    .roomType(testRoomType)
                    .build();

            CreateRoomTypeRequestDTO roomTypeRequest = CreateRoomTypeRequestDTO.builder()
                    .name("Standard")
                    .price(300000)
                    .description("Standard Room")
                    .capacity(2)
                    .facility("AC, TV")
                    .floor(1)
                    .unit(2)
                    .build();

            AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypes(Arrays.asList(roomTypeRequest))
                    .build();

            when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));
            when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor("HOT-ABC123-001", 1))
                    .thenReturn(Arrays.asList(testRoom, existingRoom)); // Rooms 101 and 105
            when(roomTypeRepository.save(any(RoomType.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(roomRepository.saveAll(any())).thenAnswer(invocation -> {
                List<Room> rooms = invocation.getArgument(0);
                assertEquals(2, rooms.size());
                assertEquals("106", rooms.get(0).getName()); // Next after 105
                assertEquals("107", rooms.get(1).getName());
                return rooms;
            });
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

            List<RoomTypeResponseDTO> result = roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request);

            assertNotNull(result);
            assertEquals(1, result.size());
        }
    }

    @Test
    @DisplayName("✅ Get Next Room Number - Non-numeric Room Names (Ignored)")
    void testAddRoomTypesToProperty_NonNumericRoomNames() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            // Room with non-numeric name
            Room nonNumericRoom = Room.builder()
                    .roomId("HOT-ABC123-001-VIP")
                    .name("VIP") // Non-numeric
                    .roomType(testRoomType)
                    .build();

            CreateRoomTypeRequestDTO roomTypeRequest = CreateRoomTypeRequestDTO.builder()
                    .name("Standard")
                    .price(300000)
                    .description("Standard Room")
                    .capacity(2)
                    .facility("AC, TV")
                    .floor(1)
                    .unit(1)
                    .build();

            AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypes(Arrays.asList(roomTypeRequest))
                    .build();

            when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));
            when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor("HOT-ABC123-001", 1))
                    .thenReturn(Arrays.asList(nonNumericRoom)); // Non-numeric room
            when(roomTypeRepository.save(any(RoomType.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(roomRepository.saveAll(any())).thenAnswer(invocation -> {
                List<Room> rooms = invocation.getArgument(0);
                assertEquals(1, rooms.size());
                assertEquals("101", rooms.get(0).getName()); // Default: 100 + 1
                return rooms;
            });
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

            List<RoomTypeResponseDTO> result = roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request);

            assertNotNull(result);
            assertEquals(1, result.size());
        }
    }

    // ========== PROPERTY TOTAL ROOM UPDATE TESTS ==========

    @Test
    @DisplayName("✅ Add Room Types - Property Total Room Updated")
    void testAddRoomTypesToProperty_PropertyTotalRoomUpdated() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            CreateRoomTypeRequestDTO roomTypeRequest = CreateRoomTypeRequestDTO.builder()
                    .name("Standard")
                    .price(300000)
                    .description("Standard Room")
                    .capacity(2)
                    .facility("AC, TV")
                    .floor(2)
                    .unit(5) // Adding 5 rooms
                    .build();

            AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypes(Arrays.asList(roomTypeRequest))
                    .build();

            testProperty.setTotalRoom(5); // Already has 5 rooms

            when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));
            when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor("HOT-ABC123-001", 2))
                    .thenReturn(new ArrayList<>());
            when(roomTypeRepository.save(any(RoomType.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(roomRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
            when(propertyRepository.save(any(Property.class))).thenAnswer(invocation -> {
                Property prop = invocation.getArgument(0);
                assertEquals(10, prop.getTotalRoom()); // Should be 5 + 5
                return prop;
            });

            List<RoomTypeResponseDTO> result = roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request);

            assertNotNull(result);
            verify(propertyRepository).save(argThat(prop -> prop.getTotalRoom() == 10));
        }
    }

    // ========== GET PROPERTY COUNTER ADDITIONAL TESTS ==========

    @Test
    @DisplayName("✅ Get Property Counter - Double Digit")
    void testGetPropertyCounter_DoubleDigit() {
        int result = roomTypeRestService.getPropertyCounter("HOT-ABC123-025");
        assertEquals(25, result);
    }

    @Test
    @DisplayName("✅ Get Property Counter - Triple Digit")
    void testGetPropertyCounter_TripleDigit() {
        int result = roomTypeRestService.getPropertyCounter("HOT-ABC123-100");
        assertEquals(100, result);
    }

    @Test
    @DisplayName("✅ Get Property Counter - Single Dash")
    void testGetPropertyCounter_SingleDash() {
        int result = roomTypeRestService.getPropertyCounter("HOT-001");
        assertEquals(1, result);
    }

    @Test
    @DisplayName("✅ Get Property Counter - Multiple Dashes")
    void testGetPropertyCounter_MultipleDashes() {
        int result = roomTypeRestService.getPropertyCounter("VIL-ABC-XYZ-050");
        assertEquals(50, result);
    }

    @Test
    @DisplayName("❌ Get Property Counter - No Dash")
    void testGetPropertyCounter_NoDash() {
        assertThrows(RuntimeException.class, () -> 
            roomTypeRestService.getPropertyCounter("HOTABC001"));
    }

    @Test
    @DisplayName("✅ Get Property Counter - Zero")
    void testGetPropertyCounter_Zero() {
        int result = roomTypeRestService.getPropertyCounter("HOT-ABC-000");
        assertEquals(0, result);
    }

    // ========== RESPONSE DTO VALIDATION TESTS ==========

    @Test
    @DisplayName("✅ Room Type Response DTO - All Fields Mapped")
    void testRoomTypeResponseDTO_AllFieldsMapped() {
        when(roomTypeRepository.findByPropertyPropertyId("HOT-ABC123-001"))
                .thenReturn(Arrays.asList(testRoomType));

        List<RoomTypeResponseDTO> result = roomTypeRestService.getRoomTypesByProperty("HOT-ABC123-001");

        assertNotNull(result);
        assertEquals(1, result.size());
        
        RoomTypeResponseDTO dto = result.get(0);
        assertEquals("001-Deluxe-1", dto.getRoomTypeId());
        assertEquals("HOT-ABC123-001", dto.getPropertyId());
        assertEquals("Deluxe", dto.getName());
        assertEquals(500000, dto.getPrice());
        assertEquals("Deluxe Room Description", dto.getDescription());
        assertEquals(2, dto.getCapacity());
        assertEquals("AC, TV, WiFi", dto.getFacility());
        assertEquals(1, dto.getFloor());
    }

    @Test
    @DisplayName("✅ Add Room Types - Room ID Generated Correctly")
    void testAddRoomTypesToProperty_RoomIdGenerated() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            CreateRoomTypeRequestDTO roomTypeRequest = CreateRoomTypeRequestDTO.builder()
                    .name("Suite")
                    .price(800000)
                    .description("Suite Room")
                    .capacity(4)
                    .facility("AC, TV, Mini Bar")
                    .floor(3)
                    .unit(1)
                    .build();

            AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypes(Arrays.asList(roomTypeRequest))
                    .build();

            when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));
            when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor("HOT-ABC123-001", 3))
                    .thenReturn(new ArrayList<>());
            when(roomTypeRepository.save(any(RoomType.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(roomRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);
            when(propertyRestService.generateRoomId("HOT-ABC123-001", "301"))
                    .thenReturn("HOT-ABC123-001-301");

            List<RoomTypeResponseDTO> result = roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request);

            assertNotNull(result);
            verify(propertyRestService).generateRoomId("HOT-ABC123-001", "301");
        }
    }

    @Test
    @DisplayName("✅ Add Room Types - Timestamps Set Correctly")
    void testAddRoomTypesToProperty_TimestampsSet() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            CreateRoomTypeRequestDTO roomTypeRequest = CreateRoomTypeRequestDTO.builder()
                    .name("Deluxe")
                    .price(500000)
                    .description("Deluxe Room")
                    .capacity(2)
                    .facility("AC, TV")
                    .floor(1)
                    .unit(1)
                    .build();

            AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                    .propertyId("HOT-ABC123-001")
                    .roomTypes(Arrays.asList(roomTypeRequest))
                    .build();

            when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));
            when(roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor("HOT-ABC123-001", 1))
                    .thenReturn(new ArrayList<>());
            when(roomTypeRepository.save(any(RoomType.class))).thenAnswer(invocation -> {
                RoomType rt = invocation.getArgument(0);
                assertNotNull(rt.getCreatedDate());
                assertNotNull(rt.getUpdatedDate());
                return rt;
            });
            when(roomRepository.saveAll(any())).thenAnswer(invocation -> {
                List<Room> rooms = invocation.getArgument(0);
                rooms.forEach(room -> {
                    assertNotNull(room.getCreatedDate());
                    assertNotNull(room.getUpdatedDate());
                });
                return rooms;
            });
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

            List<RoomTypeResponseDTO> result = roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request);

            assertNotNull(result);
        }
    }
}
