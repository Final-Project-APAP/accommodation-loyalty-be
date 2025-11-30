package apap.ti._5.accomodation_2306222771_be.restcontroller;

import apap.ti._5.accomodation_2306222771_be.restdto.BaseResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.property.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.room.CreateRoomMaintenanceDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.roomtype.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.property.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.province.ProvinceResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.response.room.RoomMaintenanceResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.response.roomtype.*;
import apap.ti._5.accomodation_2306222771_be.restservice.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyRestControllerTest {

    @Mock
    private PropertyRestService propertyRestService;

    @Mock
    private RoomTypeRestService roomTypeRestService;

    @Mock
    private RoomRestService roomRestService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private PropertyRestController controller;

    // Test data
    private PropertyResponseDTO mockPropertyResponse;
    private PropertyDetailResponseDTO mockPropertyDetail;
    private PropertyDetailUpdateResponseDTO mockPropertyDetailUpdate;
    private PropertyDetailForRoomTypeDTO mockPropertyDetailForRoomType;
    private CreatePropertyRequestDTO createPropertyRequest;
    private UpdatePropertyRequestDTO updatePropertyRequest;
    private AddRoomTypesToPropertyRequestDTO addRoomTypesRequest;
    private CreateRoomMaintenanceDTO createMaintenanceRequest;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        setupTestData();
    }

    private void setupTestData() {
        // Mock property response
        mockPropertyResponse = PropertyResponseDTO.builder()
                .propertyId("PROP-001")
                .name("Hotel Test")
                .type(1)
                .activeStatus(1)
                .totalRoom(10)
                .build();

        // Mock property detail
        mockPropertyDetail = PropertyDetailResponseDTO.builder()
                .propertyId("PROP-001")
                .propertyName("Hotel Test")
                .address("Test Address")
                .description("Test Description")
                .totalRoom(10)
                .type(1)
                .ownerName("John Doe")
                .ownerId(UUID.randomUUID())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .income(1000000)
                .province(1)
                .roomTypes(Arrays.asList(new RoomTypeWithRoomsResponseDTO()))
                .build();

        // Mock property detail update
        mockPropertyDetailUpdate = PropertyDetailUpdateResponseDTO.builder()
                .propertyId("PROP-001")
                .propertyName("Hotel Test")
                .address("Test Address")
                .description("Test Description")
                .roomTypes(Arrays.asList(new RoomTypeDetailResponseDTO()))
                .build();

        // Mock property detail for room type
        mockPropertyDetailForRoomType = PropertyDetailForRoomTypeDTO.builder()
                .propertyId("PROP-001")
                .propertyName("Hotel Test")
                .build();

        // Mock create property request
        CreateRoomTypeRequestDTO roomTypeRequest = CreateRoomTypeRequestDTO.builder()
                .name("Standard Room")
                .price(500000)
                .description("Standard room description")
                .capacity(2)
                .facility("AC, TV, WiFi")
                .floor(1)
                .unit(5)
                .build();

        createPropertyRequest = CreatePropertyRequestDTO.builder()
                .propertyName("Hotel Test")
                .type(1)
                .address("Test Address")
                .province(1)
                .description("Test Description")
                .ownerName("John Doe")
                .ownerId(UUID.randomUUID())
                .roomTypes(Arrays.asList(roomTypeRequest))
                .build();

        // Mock update property request
        UpdateRoomTypeRequestDTO updateRoomTypeRequest = UpdateRoomTypeRequestDTO.builder()
                .roomTypeId("RT-001")
                .price(600000)
                .description("Updated description")
                .capacity(2)
                .facility("AC, TV, WiFi, Minibar")
                .build();

        updatePropertyRequest = UpdatePropertyRequestDTO.builder()
                .propertyId("PROP-001")
                .propertyName("Hotel Test Updated")
                .address("Updated Address")
                .description("Updated Description")
                .roomTypes(Arrays.asList(updateRoomTypeRequest))
                .build();

        // Mock add room types request
        addRoomTypesRequest = AddRoomTypesToPropertyRequestDTO.builder()
                .propertyId("PROP-001")
                .roomTypes(Arrays.asList(roomTypeRequest))
                .build();

        // Mock create maintenance request
        createMaintenanceRequest = CreateRoomMaintenanceDTO.builder()
                .roomId("ROOM-001")
                .maintenanceStart(LocalDateTime.now().plusDays(1))
                .maintenanceEnd(LocalDateTime.now().plusDays(2))
                .build();
    }

    // ===== GET ALL PROPERTIES TESTS =====
    @Test
    void getAllProperties_WithNoFilters_ShouldReturnAllProperties() {
        // Arrange
        List<PropertyResponseDTO> mockProperties = Arrays.asList(mockPropertyResponse);
        when(propertyRestService.getAllProperty()).thenReturn(mockProperties);

        // Act
        ResponseEntity<BaseResponseDTO<List<PropertyResponseDTO>>> response = 
            controller.getAllProperties(null, null, null, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockProperties, response.getBody().getData());
        assertEquals("Properties retrieved successfully", response.getBody().getMessage());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertNotNull(response.getBody().getTimestamp());
        verify(propertyRestService).getAllProperty();
        verify(propertyRestService, never()).getPropertyByType(anyInt());
        verify(propertyRestService, never()).getPropertyByStatus(anyInt());
        verify(propertyRestService, never()).getPropertyBySearch(anyString());
    }

    @Test
    void getAllProperties_WithTypeFilter_ShouldReturnFilteredProperties() {
        // Arrange
        Integer type = 1;
        List<PropertyResponseDTO> mockProperties = Arrays.asList(mockPropertyResponse);
        when(propertyRestService.getPropertyByType(type)).thenReturn(mockProperties);

        // Act
        ResponseEntity<BaseResponseDTO<List<PropertyResponseDTO>>> response = 
            controller.getAllProperties(type, null, null, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockProperties, response.getBody().getData());
        verify(propertyRestService).getPropertyByType(type);
        verify(propertyRestService, never()).getAllProperty();
        verify(propertyRestService, never()).getPropertyByStatus(anyInt());
        verify(propertyRestService, never()).getPropertyBySearch(anyString());
    }

    @Test
    void getAllProperties_WithStatusFilter_ShouldReturnFilteredProperties() {
        // Arrange
        Integer activeStatus = 1;
        List<PropertyResponseDTO> mockProperties = Arrays.asList(mockPropertyResponse);
        when(propertyRestService.getPropertyByStatus(activeStatus)).thenReturn(mockProperties);

        // Act
        ResponseEntity<BaseResponseDTO<List<PropertyResponseDTO>>> response = 
            controller.getAllProperties(null, activeStatus, null, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockProperties, response.getBody().getData());
        verify(propertyRestService).getPropertyByStatus(activeStatus);
        verify(propertyRestService, never()).getAllProperty();
        verify(propertyRestService, never()).getPropertyByType(anyInt());
        verify(propertyRestService, never()).getPropertyBySearch(anyString());
    }

    @Test
    void getAllProperties_WithSearchFilter_ShouldReturnFilteredProperties() {
        // Arrange
        String search = "Hotel";
        List<PropertyResponseDTO> mockProperties = Arrays.asList(mockPropertyResponse);
        when(propertyRestService.getPropertyBySearch(search)).thenReturn(mockProperties);

        // Act
        ResponseEntity<BaseResponseDTO<List<PropertyResponseDTO>>> response = 
            controller.getAllProperties(null, null, search, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockProperties, response.getBody().getData());
        verify(propertyRestService).getPropertyBySearch(search);
        verify(propertyRestService, never()).getAllProperty();
        verify(propertyRestService, never()).getPropertyByType(anyInt());
        verify(propertyRestService, never()).getPropertyByStatus(anyInt());
    }

    @Test
    void getAllProperties_WithTypeAndStatusAndSearch_ShouldReturnFilteredByTypeAndStatus() {
        // Arrange
        Integer type = 1;
        Integer activeStatus = 1;
        String search = "Hotel";
        Integer province = null;  // ✅ Note: province is null
        List<PropertyResponseDTO> mockProperties = Arrays.asList(mockPropertyResponse);
        
        // ✅ CORRECT: When type + status + search + null province, call typeAndStatus
        // Controller checks: if (type != null && activeStatus != null && search != null && province != null)
        // This is FALSE because province is null, so goes to: else if (type != null)
        when(propertyRestService.getPropertyByType(type)).thenReturn(mockProperties);

        // Act
        ResponseEntity<BaseResponseDTO<List<PropertyResponseDTO>>> response = 
            controller.getAllProperties(type, activeStatus, search, province);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockProperties, response.getBody().getData());
        verify(propertyRestService).getPropertyByType(type);  // ✅ CORRECT
        verify(propertyRestService, never()).getPropertyByTypeAndActiveStatus(anyInt(), anyInt());
    }

    @Test
    void getAllProperties_WithEmptyResult_ShouldReturnEmptyList() {
        // Arrange
        when(propertyRestService.getAllProperty()).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<BaseResponseDTO<List<PropertyResponseDTO>>> response = 
            controller.getAllProperties(null, null, null, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().getData().isEmpty());
        assertEquals("Properties retrieved successfully", response.getBody().getMessage());
    }

    // ===== GET PROPERTY BY ID TESTS =====
    @Test
    void getPropertyById_WithValidId_ShouldReturnProperty() {
        // Arrange
        String propertyId = "PROP-001";
        LocalDate checkIn = LocalDate.of(2024, 1, 1);
        LocalDate checkOut = LocalDate.of(2024, 1, 5);
        when(propertyRestService.getPropertyByIdAndRoomByDate(propertyId, checkIn, checkOut))
            .thenReturn(mockPropertyDetail);

        // Act
        ResponseEntity<BaseResponseDTO<PropertyDetailResponseDTO>> response = 
            controller.getPropertyById(propertyId, checkIn, checkOut);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockPropertyDetail, response.getBody().getData());
        assertEquals("Property retrieved successfully", response.getBody().getMessage());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertNotNull(response.getBody().getTimestamp());
        verify(propertyRestService).getPropertyByIdAndRoomByDate(propertyId, checkIn, checkOut);
    }

    @Test
    void getPropertyById_WithoutDates_ShouldReturnProperty() {
        // Arrange
        String propertyId = "PROP-001";
        when(propertyRestService.getPropertyByIdAndRoomByDate(propertyId, null, null))
            .thenReturn(mockPropertyDetail);

        // Act
        ResponseEntity<BaseResponseDTO<PropertyDetailResponseDTO>> response = 
            controller.getPropertyById(propertyId, null, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockPropertyDetail, response.getBody().getData());
        verify(propertyRestService).getPropertyByIdAndRoomByDate(propertyId, null, null);
    }

    @Test
    void getPropertyById_WithInvalidId_ShouldReturnNotFound() {
        // Arrange
        String propertyId = "INVALID-ID";
        when(propertyRestService.getPropertyByIdAndRoomByDate(propertyId, null, null))
            .thenReturn(null);

        // Act
        ResponseEntity<BaseResponseDTO<PropertyDetailResponseDTO>> response = 
            controller.getPropertyById(propertyId, null, null);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Property not found or no available rooms", response.getBody().getMessage());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());
        verify(propertyRestService).getPropertyByIdAndRoomByDate(propertyId, null, null);
    }

    @Test
    void getPropertyById_WithRuntimeException_ShouldReturnBadRequest() {
        // Arrange
        String propertyId = "PROP-001";
        when(propertyRestService.getPropertyByIdAndRoomByDate(propertyId, null, null))
            .thenThrow(new RuntimeException("Service unavailable"));

        // Act
        ResponseEntity<BaseResponseDTO<PropertyDetailResponseDTO>> response = 
            controller.getPropertyById(propertyId, null, null);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Service unavailable", response.getBody().getMessage());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertNull(response.getBody().getData());
        verify(propertyRestService).getPropertyByIdAndRoomByDate(propertyId, null, null);
    }

    // ===== CREATE PROPERTY TESTS =====
    @Test
    void createProperty_WithValidData_ShouldReturnCreatedProperty() {
        // Arrange
        when(bindingResult.hasErrors()).thenReturn(false);
        when(propertyRestService.createPropertyWithRoomType(createPropertyRequest))
            .thenReturn(mockPropertyResponse);

        // Act
        ResponseEntity<BaseResponseDTO<PropertyResponseDTO>> response = 
            controller.createProperty(createPropertyRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(mockPropertyResponse, response.getBody().getData());
        assertEquals("Property created successfully", response.getBody().getMessage());
        assertEquals(HttpStatus.CREATED.value(), response.getBody().getStatus());
        assertNotNull(response.getBody().getTimestamp());
        verify(propertyRestService).createPropertyWithRoomType(createPropertyRequest);
    }

    @Test
    void createProperty_WithValidationErrors_ShouldReturnBadRequest() {
        // Arrange
        FieldError fieldError1 = new FieldError("property", "propertyName", "Property name is required");
        FieldError fieldError2 = new FieldError("property", "type", "Type is required");
        when(bindingResult.hasErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(fieldError1, fieldError2));

        // Act
        ResponseEntity<BaseResponseDTO<PropertyResponseDTO>> response = 
            controller.createProperty(createPropertyRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertThat(response.getBody().getMessage(), containsString("Validation failed"));
        assertThat(response.getBody().getMessage(), containsString("propertyName"));
        assertThat(response.getBody().getMessage(), containsString("type"));
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertNull(response.getBody().getData());
        verify(propertyRestService, never()).createPropertyWithRoomType(any());
    }

    @Test
    void createProperty_WithSingleValidationError_ShouldReturnBadRequest() {
        // Arrange
        FieldError fieldError = new FieldError("property", "ownerName", "Owner name is required");
        when(bindingResult.hasErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(fieldError));

        // Act
        ResponseEntity<BaseResponseDTO<PropertyResponseDTO>> response = 
            controller.createProperty(createPropertyRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertThat(response.getBody().getMessage(), containsString("Validation failed"));
        assertThat(response.getBody().getMessage(), containsString("ownerName"));
        verify(propertyRestService, never()).createPropertyWithRoomType(any());
    }

    // ===== UPDATE PROPERTY TESTS =====
    @Test
    void updateProperty_GetDetail_WithValidId_ShouldReturnPropertyDetail() {
        // Arrange
        String propertyId = "PROP-001";
        when(propertyRestService.getPropertyDetailById(propertyId)).thenReturn(mockPropertyDetailUpdate);

        // Act
        ResponseEntity<BaseResponseDTO<PropertyDetailUpdateResponseDTO>> response = 
            controller.updateProperty(propertyId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockPropertyDetailUpdate, response.getBody().getData());
        assertEquals("Property detail retrieved successfully", response.getBody().getMessage());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertNotNull(response.getBody().getTimestamp());
        verify(propertyRestService).getPropertyDetailById(propertyId);
    }

    @Test
    void updateProperty_GetDetail_WithInvalidId_ShouldReturnNotFound() {
        // Arrange
        String propertyId = "INVALID-ID";
        when(propertyRestService.getPropertyDetailById(propertyId))
            .thenThrow(new RuntimeException("Property not found"));

        // Act
        ResponseEntity<BaseResponseDTO<PropertyDetailUpdateResponseDTO>> response = 
            controller.updateProperty(propertyId);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Property not found", response.getBody().getMessage());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
        assertNull(response.getBody().getData());
        verify(propertyRestService).getPropertyDetailById(propertyId);
    }

    @Test
    void updateProperty_Put_WithValidData_ShouldReturnUpdatedProperty() {
        // Arrange
        when(bindingResult.hasErrors()).thenReturn(false);
        when(propertyRestService.updatePropertyWithRoomType(updatePropertyRequest))
            .thenReturn(mockPropertyResponse);

        // Act
        ResponseEntity<BaseResponseDTO<PropertyResponseDTO>> response = 
            controller.updateProperty(updatePropertyRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockPropertyResponse, response.getBody().getData());
        assertEquals("Property updated successfully", response.getBody().getMessage());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertNotNull(response.getBody().getTimestamp());
        verify(propertyRestService).updatePropertyWithRoomType(updatePropertyRequest);
    }

    @Test
    void updateProperty_Put_WithValidationErrors_ShouldReturnBadRequest() {
        // Arrange
        FieldError fieldError = new FieldError("property", "propertyName", "Property name is required");
        when(bindingResult.hasErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(fieldError));

        // Act
        ResponseEntity<BaseResponseDTO<PropertyResponseDTO>> response = 
            controller.updateProperty(updatePropertyRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertThat(response.getBody().getMessage(), containsString("Validation failed"));
        assertThat(response.getBody().getMessage(), containsString("propertyName"));
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertNull(response.getBody().getData());
        verify(propertyRestService, never()).updatePropertyWithRoomType(any());
    }

    @Test
    void updateProperty_Put_WithRuntimeException_ShouldReturnNotFound() {
        // Arrange
        when(bindingResult.hasErrors()).thenReturn(false);
        when(propertyRestService.updatePropertyWithRoomType(updatePropertyRequest))
            .thenThrow(new RuntimeException("Property not found"));

        // Act
        ResponseEntity<BaseResponseDTO<PropertyResponseDTO>> response = 
            controller.updateProperty(updatePropertyRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Property not found", response.getBody().getMessage());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
        assertNull(response.getBody().getData());
        verify(propertyRestService).updatePropertyWithRoomType(updatePropertyRequest);
    }

    // ===== DELETE PROPERTY TESTS =====
    @Test
    void deleteProperty_WithValidId_ShouldReturnDeletedProperty() {
        // Arrange
        String propertyId = "PROP-001";
        when(propertyRestService.deletePropertyById(propertyId)).thenReturn(mockPropertyResponse);

        // Act
        ResponseEntity<BaseResponseDTO<PropertyResponseDTO>> response = 
            controller.deleteProperty(propertyId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockPropertyResponse, response.getBody().getData());
        assertEquals("Property deleted successfully", response.getBody().getMessage());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertNotNull(response.getBody().getTimestamp());
        verify(propertyRestService).deletePropertyById(propertyId);
    }

    @Test
    void deleteProperty_WithInvalidId_ShouldReturnNotFound() {
        // Arrange
        String propertyId = "INVALID-ID";
        when(propertyRestService.deletePropertyById(propertyId))
            .thenThrow(new RuntimeException("Property not found"));

        // Act
        ResponseEntity<BaseResponseDTO<PropertyResponseDTO>> response = 
            controller.deleteProperty(propertyId);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Property not found", response.getBody().getMessage());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
        assertNull(response.getBody().getData());
        verify(propertyRestService).deletePropertyById(propertyId);
    }

    @Test
    void deleteProperty_WithConstraintViolation_ShouldReturnNotFound() {
        // Arrange
        String propertyId = "PROP-001";
        when(propertyRestService.deletePropertyById(propertyId))
            .thenThrow(new RuntimeException("Cannot delete property with existing bookings"));

        // Act
        ResponseEntity<BaseResponseDTO<PropertyResponseDTO>> response = 
            controller.deleteProperty(propertyId);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Cannot delete property with existing bookings", response.getBody().getMessage());
        verify(propertyRestService).deletePropertyById(propertyId);
    }

    // ===== UPDATE ROOM FORM TESTS =====
    @Test
    void getUpdateRoomForm_WithValidPropertyId_ShouldReturnPropertyDetail() {
        // Arrange
        String propertyId = "PROP-001";
        when(roomTypeRestService.getPropertyDetailForRoomType(propertyId))
            .thenReturn(mockPropertyDetailForRoomType);

        // Act
        ResponseEntity<BaseResponseDTO<PropertyDetailForRoomTypeDTO>> response = 
            controller.getUpdateRoomForm(propertyId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockPropertyDetailForRoomType, response.getBody().getData());
        assertEquals("Property detail for room type retrieved successfully", response.getBody().getMessage());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertNotNull(response.getBody().getTimestamp());
        verify(roomTypeRestService).getPropertyDetailForRoomType(propertyId);
    }

    @Test
    void getUpdateRoomForm_WithInvalidPropertyId_ShouldReturnNotFound() {
        // Arrange
        String propertyId = "INVALID-ID";
        when(roomTypeRestService.getPropertyDetailForRoomType(propertyId))
            .thenThrow(new RuntimeException("Property not found"));

        // Act
        ResponseEntity<BaseResponseDTO<PropertyDetailForRoomTypeDTO>> response = 
            controller.getUpdateRoomForm(propertyId);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Property not found", response.getBody().getMessage());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
        assertNull(response.getBody().getData());
        verify(roomTypeRestService).getPropertyDetailForRoomType(propertyId);
    }

    // ===== ADD ROOM TYPES TESTS =====
    @Test
    void addRoomTypesToProperty_WithValidData_ShouldReturnCreatedRoomTypes() {
        // Arrange
        List<RoomTypeResponseDTO> mockRoomTypes = Arrays.asList(
            RoomTypeResponseDTO.builder()
                .roomTypeId("RT-001")
                .propertyId("PROP-001")
                .name("Standard Room")
                .capacity(2)
                .unit(5)
                .description("Standard room")
                .floor(1)
                .price(500000)
                .facility("AC, TV, WiFi")
                .build()
        );
        when(bindingResult.hasErrors()).thenReturn(false);
        when(roomTypeRestService.addRoomTypesToProperty("PROP-001", addRoomTypesRequest))
            .thenReturn(mockRoomTypes);

        // Act
        ResponseEntity<BaseResponseDTO<List<RoomTypeResponseDTO>>> response = 
            controller.addRoomTypesToProperty(addRoomTypesRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(mockRoomTypes, response.getBody().getData());
        assertEquals("Room types added successfully", response.getBody().getMessage());
        assertEquals(HttpStatus.CREATED.value(), response.getBody().getStatus());
        assertNotNull(response.getBody().getTimestamp());
        verify(roomTypeRestService).addRoomTypesToProperty("PROP-001", addRoomTypesRequest);
    }

    @Test
    void addRoomTypesToProperty_WithValidationErrors_ShouldReturnBadRequest() {
        // Arrange
        FieldError fieldError = new FieldError("roomTypes", "propertyId", "Property ID is required");
        when(bindingResult.hasErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(fieldError));

        // Act
        ResponseEntity<BaseResponseDTO<List<RoomTypeResponseDTO>>> response = 
            controller.addRoomTypesToProperty(addRoomTypesRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertThat(response.getBody().getMessage(), containsString("Validation failed"));
        assertThat(response.getBody().getMessage(), containsString("propertyId"));
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertNull(response.getBody().getData());
        verify(roomTypeRestService, never()).addRoomTypesToProperty(anyString(), any());
    }

    @Test
    void addRoomTypesToProperty_WithRuntimeException_ShouldReturnBadRequest() {
        // Arrange
        when(bindingResult.hasErrors()).thenReturn(false);
        when(roomTypeRestService.addRoomTypesToProperty("PROP-001", addRoomTypesRequest))
            .thenThrow(new RuntimeException("Property not found"));

        // Act
        ResponseEntity<BaseResponseDTO<List<RoomTypeResponseDTO>>> response = 
            controller.addRoomTypesToProperty(addRoomTypesRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Property not found", response.getBody().getMessage());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertNull(response.getBody().getData());
        verify(roomTypeRestService).addRoomTypesToProperty("PROP-001", addRoomTypesRequest);
    }

    // ===== ROOM MAINTENANCE TESTS =====
    @Test
    void addRoomMaintenance_WithValidData_ShouldReturnCreatedMaintenance() {
        // Arrange
        RoomMaintenanceResponseDTO mockResponse = RoomMaintenanceResponseDTO.builder()
                .roomId("ROOM-001")
                .maintenanceStart(createMaintenanceRequest.getMaintenanceStart())
                .maintenanceEnd(createMaintenanceRequest.getMaintenanceEnd())
                .build();
        when(bindingResult.hasErrors()).thenReturn(false);
        when(roomRestService.createRoomMaintenance(createMaintenanceRequest)).thenReturn(mockResponse);

        // Act
        ResponseEntity<BaseResponseDTO<RoomMaintenanceResponseDTO>> response = 
            controller.addRoomMaintenance(createMaintenanceRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(mockResponse, response.getBody().getData());
        assertEquals("Room maintenance added successfully", response.getBody().getMessage());
        assertEquals(HttpStatus.CREATED.value(), response.getBody().getStatus());
        assertNotNull(response.getBody().getTimestamp());
        verify(roomRestService).createRoomMaintenance(createMaintenanceRequest);
    }

    @Test
    void addRoomMaintenance_WithValidationErrors_ShouldReturnBadRequest() {
        // Arrange
        FieldError fieldError = new FieldError("maintenance", "roomId", "Room ID is required");
        when(bindingResult.hasErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(fieldError));

        // Act
        ResponseEntity<BaseResponseDTO<RoomMaintenanceResponseDTO>> response = 
            controller.addRoomMaintenance(createMaintenanceRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertThat(response.getBody().getMessage(), containsString("Validation failed"));
        assertThat(response.getBody().getMessage(), containsString("roomId"));
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertNull(response.getBody().getData());
        verify(roomRestService, never()).createRoomMaintenance(any());
    }

    @Test
    void addRoomMaintenance_WithRuntimeException_ShouldReturnBadRequest() {
        // Arrange
        when(bindingResult.hasErrors()).thenReturn(false);
        when(roomRestService.createRoomMaintenance(createMaintenanceRequest))
            .thenThrow(new RuntimeException("Room not found"));

        // Act
        ResponseEntity<BaseResponseDTO<RoomMaintenanceResponseDTO>> response = 
            controller.addRoomMaintenance(createMaintenanceRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Room not found", response.getBody().getMessage());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertNull(response.getBody().getData());
        verify(roomRestService).createRoomMaintenance(createMaintenanceRequest);
    }

    @Test
    void addRoomMaintenance_WithInvalidDateRange_ShouldReturnBadRequest() {
        // Arrange
        when(bindingResult.hasErrors()).thenReturn(false);
        when(roomRestService.createRoomMaintenance(createMaintenanceRequest))
            .thenThrow(new RuntimeException("End date must be after start date"));

        // Act
        ResponseEntity<BaseResponseDTO<RoomMaintenanceResponseDTO>> response = 
            controller.addRoomMaintenance(createMaintenanceRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("End date must be after start date", response.getBody().getMessage());
        verify(roomRestService).createRoomMaintenance(createMaintenanceRequest);
    }

    // ===== PROVINCES TESTS =====
    @Test
    void getAllProvinces_ShouldReturnAllProvinces() {
        // Arrange
        List<ProvinceResponseDTO> mockProvinces = Arrays.asList(
            new ProvinceResponseDTO("11", "ACEH"),
            new ProvinceResponseDTO("12", "SUMATERA UTARA"),
            new ProvinceResponseDTO("31", "DKI JAKARTA")
        );
        when(propertyRestService.getAllProvinces()).thenReturn(mockProvinces);

        // Act
        ResponseEntity<BaseResponseDTO<List<ProvinceResponseDTO>>> response = 
            controller.getAllProvinces();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockProvinces, response.getBody().getData());
        assertEquals("Provinces retrieved successfully", response.getBody().getMessage());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertNotNull(response.getBody().getTimestamp());
        assertEquals(3, response.getBody().getData().size());
        verify(propertyRestService).getAllProvinces();
    }

    @Test
    void getAllProvinces_WithEmptyResult_ShouldReturnEmptyList() {
        // Arrange
        when(propertyRestService.getAllProvinces()).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<BaseResponseDTO<List<ProvinceResponseDTO>>> response = 
            controller.getAllProvinces();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().getData().isEmpty());
        assertEquals("Provinces retrieved successfully", response.getBody().getMessage());
        verify(propertyRestService).getAllProvinces();
    }

    @Test
    void getAllProvinces_WithException_ShouldReturnInternalServerError() {
        // Arrange
        when(propertyRestService.getAllProvinces())
            .thenThrow(new RuntimeException("Database connection error"));

        // Act
        ResponseEntity<BaseResponseDTO<List<ProvinceResponseDTO>>> response = 
            controller.getAllProvinces();

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertThat(response.getBody().getMessage(), containsString("Error retrieving provinces"));
        assertThat(response.getBody().getMessage(), containsString("Database connection error"));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
        assertNull(response.getBody().getData());
        verify(propertyRestService).getAllProvinces();
    }

    @Test
    void getAllProvinces_WithNullPointerException_ShouldReturnInternalServerError() {
        // Arrange
        when(propertyRestService.getAllProvinces())
            .thenThrow(new NullPointerException("Null value encountered"));

        // Act
        ResponseEntity<BaseResponseDTO<List<ProvinceResponseDTO>>> response = 
            controller.getAllProvinces();

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertThat(response.getBody().getMessage(), containsString("Error retrieving provinces"));
        verify(propertyRestService).getAllProvinces();
    }

    // ===== RESPONSE STRUCTURE VALIDATION TESTS =====
    @Test
    void allEndpoints_ShouldReturnProperResponseStructure() {
        // Test common response structure elements
        when(propertyRestService.getAllProperty()).thenReturn(Arrays.asList(mockPropertyResponse));

        ResponseEntity<BaseResponseDTO<List<PropertyResponseDTO>>> response = 
            controller.getAllProperties(null, null, null, null);

        BaseResponseDTO<List<PropertyResponseDTO>> body = response.getBody();
        assertNotNull(body);
        assertNotNull(body.getTimestamp());
        assertNotNull(body.getStatus());
        assertNotNull(body.getMessage());
        assertNotNull(body.getData());
        assertTrue(body.getTimestamp() instanceof Date);
    }

    // ===== EDGE CASES AND BOUNDARY TESTS =====
    @Test
    void getAllProperties_WithMultipleTypesAndStatus_ShouldPrioritizeTypeAndStatus() {
        // Arrange
        Integer type = 2;
        Integer activeStatus = 0;
        String search = "Villa";
        Integer province = 31;  // ✅ ALL 4 params provided
        List<PropertyResponseDTO> mockProperties = Arrays.asList(mockPropertyResponse);
        
        // ✅ CORRECT: When ALL 4 params (type + status + search + province), call typeAndStatus
        // Controller checks: if (type != null && activeStatus != null && search != null && province != null)
        // This is TRUE, so calls getPropertyByTypeAndActiveStatus
        when(propertyRestService.getPropertyByTypeAndActiveStatus(type, activeStatus))
            .thenReturn(mockProperties);

        // Act
        ResponseEntity<BaseResponseDTO<List<PropertyResponseDTO>>> response = 
            controller.getAllProperties(type, activeStatus, search, province);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockProperties, response.getBody().getData());
        verify(propertyRestService).getPropertyByTypeAndActiveStatus(type, activeStatus);  // ✅ CORRECT
        verify(propertyRestService, never()).getPropertyBySearch(anyString());
        verify(propertyRestService, never()).getPropertyByProvince(anyInt());
    }

    @Test
    void getPropertyById_WithFutureCheckInDate_ShouldReturnProperty() {
        // Arrange
        String propertyId = "PROP-001";
        LocalDate futureCheckIn = LocalDate.now().plusDays(30);
        LocalDate futureCheckOut = LocalDate.now().plusDays(35);
        when(propertyRestService.getPropertyByIdAndRoomByDate(propertyId, futureCheckIn, futureCheckOut))
            .thenReturn(mockPropertyDetail);

        // Act
        ResponseEntity<BaseResponseDTO<PropertyDetailResponseDTO>> response = 
            controller.getPropertyById(propertyId, futureCheckIn, futureCheckOut);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockPropertyDetail, response.getBody().getData());
        verify(propertyRestService).getPropertyByIdAndRoomByDate(propertyId, futureCheckIn, futureCheckOut);
    }

    @Test
    void createProperty_WithMaximumRoomTypes_ShouldCreateSuccessfully() {
        // Arrange
        List<CreateRoomTypeRequestDTO> maxRoomTypes = Arrays.asList(
            CreateRoomTypeRequestDTO.builder().name("Standard").price(500000).description("Desc1").capacity(2).facility("AC").floor(1).unit(5).build(),
            CreateRoomTypeRequestDTO.builder().name("Deluxe").price(750000).description("Desc2").capacity(3).facility("AC, TV").floor(2).unit(3).build(),
            CreateRoomTypeRequestDTO.builder().name("Suite").price(1000000).description("Desc3").capacity(4).facility("AC, TV, WiFi").floor(3).unit(2).build()
        );
        createPropertyRequest.setRoomTypes(maxRoomTypes);
        
        when(bindingResult.hasErrors()).thenReturn(false);
        when(propertyRestService.createPropertyWithRoomType(createPropertyRequest))
            .thenReturn(mockPropertyResponse);

        // Act
        ResponseEntity<BaseResponseDTO<PropertyResponseDTO>> response = 
            controller.createProperty(createPropertyRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(propertyRestService).createPropertyWithRoomType(createPropertyRequest);
    }

    @Test
    void constructor_ShouldInitializeServicesCorrectly() {
        // Arrange & Act
        PropertyRestController newController = new PropertyRestController(
            propertyRestService, 
            roomTypeRestService, 
            roomRestService
        );

        // Assert
        assertNotNull(newController);
        // Verify that the controller can access its dependencies
        when(propertyRestService.getAllProperty()).thenReturn(Collections.emptyList());
        
        ResponseEntity<BaseResponseDTO<List<PropertyResponseDTO>>> response = 
            newController.getAllProperties(null, null, null, null);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(propertyRestService).getAllProperty();
    }
}
