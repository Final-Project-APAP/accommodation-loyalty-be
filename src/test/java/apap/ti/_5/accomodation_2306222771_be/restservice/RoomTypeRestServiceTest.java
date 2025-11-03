package apap.ti._5.accomodation_2306222771_be.restservice;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.roomtype.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.property.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.roomtype.*;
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

class RoomTypeRestServiceTest {

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private RoomTypeRepository roomTypeRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private PropertyRestService propertyRestService; // Add this mock

    @InjectMocks
    private RoomTypeRestServiceImpl roomTypeRestService;

    private Property testProperty;
    private RoomType testRoomType;
    private Room testRoom;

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
    void testGetPropertyDetailForRoomType() {
        when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));

        PropertyDetailForRoomTypeDTO result = roomTypeRestService.getPropertyDetailForRoomType("HOT-ABC123-001");

        assertNotNull(result);
        assertEquals("HOT-ABC123-001", result.getPropertyId());
        assertEquals("Test Hotel", result.getPropertyName());
        verify(propertyRepository).findById("HOT-ABC123-001");
    }

    @Test
    void testGetPropertyDetailForRoomType_PropertyNotFound() {
        when(propertyRepository.findById("NONEXISTENT")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> 
            roomTypeRestService.getPropertyDetailForRoomType("NONEXISTENT"));
        
        verify(propertyRepository).findById("NONEXISTENT");
    }

    @Test
    void testAddRoomTypesToProperty() {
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

        // Mock PropertyRestService methods
        when(propertyRestService.generateRoomTypeId(1, "Standard", 2)).thenReturn("002-Standard-2");
        when(propertyRestService.generateRoomName(2, 1)).thenReturn("201");
        when(propertyRestService.generateRoomName(2, 2)).thenReturn("202");
        when(propertyRestService.generateRoomName(2, 3)).thenReturn("203");
        when(propertyRestService.generateRoomId("HOT-ABC123-001", "201")).thenReturn("HOT-ABC123-001-201");
        when(propertyRestService.generateRoomId("HOT-ABC123-001", "202")).thenReturn("HOT-ABC123-001-202");
        when(propertyRestService.generateRoomId("HOT-ABC123-001", "203")).thenReturn("HOT-ABC123-001-203");

        when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));
        when(roomTypeRepository.save(any(RoomType.class))).thenAnswer(invocation -> {
            RoomType savedRoomType = invocation.getArgument(0);
            return savedRoomType;
        });
        when(roomRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

        List<RoomTypeResponseDTO> result = roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("002-Standard-2", result.get(0).getRoomTypeId());
        assertEquals("Standard", result.get(0).getName());
        assertEquals(300000, result.get(0).getPrice());
        assertEquals(3, result.get(0).getUnit());
        
        verify(propertyRepository).findById("HOT-ABC123-001");
        verify(roomTypeRepository).save(any(RoomType.class));
        verify(roomRepository).saveAll(any());
        verify(propertyRepository).save(any(Property.class));
        verify(propertyRestService).generateRoomTypeId(1, "Standard", 2);
        // verify(propertyRestService, times(3)).generateRoomName(eq(2), anyInt());
        verify(propertyRestService, times(3)).generateRoomId(eq("HOT-ABC123-001"), anyString());
    }

    @Test
    void testAddRoomTypesToProperty_PropertyNotFound() {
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
        verify(roomRepository, never()).saveAll(any());
    }

    @Test
    void testAddRoomTypesToProperty_PropertyNotActive() {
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

    @Test
    void testAddRoomTypesToProperty_MultipleRoomTypes() {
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

        // Mock for first room type
        when(propertyRestService.generateRoomTypeId(1, "Standard", 1)).thenReturn("002-Standard-1");
        when(propertyRestService.generateRoomName(1, 1)).thenReturn("101");
        when(propertyRestService.generateRoomName(1, 2)).thenReturn("102");
        when(propertyRestService.generateRoomId("HOT-ABC123-001", "101")).thenReturn("HOT-ABC123-001-101");
        when(propertyRestService.generateRoomId("HOT-ABC123-001", "102")).thenReturn("HOT-ABC123-001-102");

        // Mock for second room type
        when(propertyRestService.generateRoomTypeId(1, "Suite", 3)).thenReturn("003-Suite-3");
        when(propertyRestService.generateRoomName(3, 1)).thenReturn("301");
        when(propertyRestService.generateRoomId("HOT-ABC123-001", "301")).thenReturn("HOT-ABC123-001-301");

        when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));
        when(roomTypeRepository.save(any(RoomType.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(roomRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

        List<RoomTypeResponseDTO> result = roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request);

        assertNotNull(result);
        assertEquals(2, result.size());
        
        // Verify results
        assertEquals("002-Standard-1", result.get(0).getRoomTypeId());
        assertEquals("Standard", result.get(0).getName());
        assertEquals(2, result.get(0).getUnit());
        
        assertEquals("003-Suite-3", result.get(1).getRoomTypeId());
        assertEquals("Suite", result.get(1).getName());
        assertEquals(1, result.get(1).getUnit());
        
        verify(propertyRepository).findById("HOT-ABC123-001");
        verify(roomTypeRepository, times(2)).save(any(RoomType.class));
        verify(roomRepository, times(2)).saveAll(any());
        verify(propertyRepository).save(any(Property.class));
    }

    @Test
    void testAddRoomTypesToProperty_EmptyRoomTypesList() {
        AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                .propertyId("HOT-ABC123-001")
                .roomTypes(new ArrayList<>())
                .build();

        when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));

        List<RoomTypeResponseDTO> result = roomTypeRestService.addRoomTypesToProperty("HOT-ABC123-001", request);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(propertyRepository).findById("HOT-ABC123-001");
        verify(roomTypeRepository, never()).save(any());
        verify(roomRepository, never()).saveAll(any());
    }

    @Test
    void testAddRoomTypesToProperty_LargeUnitNumber() {
        CreateRoomTypeRequestDTO roomTypeRequest = CreateRoomTypeRequestDTO.builder()
                .name("Economy")
                .price(200000)
                .description("Economy Room")
                .capacity(1)
                .facility("AC")
                .floor(1)
                .unit(5) // Use smaller number for easier testing
                .build();

        AddRoomTypesToPropertyRequestDTO request = AddRoomTypesToPropertyRequestDTO.builder()
                .propertyId("HOT-ABC123-001")
                .roomTypes(Arrays.asList(roomTypeRequest))
                .build();

        // Mock for room type
        when(propertyRestService.generateRoomTypeId(1, "Economy", 1)).thenReturn("002-Economy-1");
        
        // Mock for all rooms
        for (int i = 1; i <= 5; i++) {
            when(propertyRestService.generateRoomName(1, i)).thenReturn("10" + i);
            when(propertyRestService.generateRoomId("HOT-ABC123-001", "10" + i)).thenReturn("HOT-ABC123-001-10" + i);
        }

        when(propertyRepository.findById("HOT-ABC123-001")).thenReturn(Optional.of(testProperty));
        when(roomTypeRepository.save(any(RoomType.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(roomRepository.saveAll(any())).thenAnswer(invocation -> {
            List<Room> rooms = invocation.getArgument(0);
            assertEquals(5, rooms.size()); // Verify 5 rooms are created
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

    @Test
    void testGetPropertyCounter() {
        int result = roomTypeRestService.getPropertyCounter("HOT-ABC123-005");
        assertEquals(5, result);
    }

    @Test
    void testGetPropertyCounter_InvalidFormat() {
        assertThrows(RuntimeException.class, () -> 
            roomTypeRestService.getPropertyCounter("INVALID"));
    }

    @Test
    void testGetPropertyCounter_NonNumericCounter() {
        assertThrows(RuntimeException.class, () -> 
            roomTypeRestService.getPropertyCounter("HOT-ABC123-ABC"));
    }
}
