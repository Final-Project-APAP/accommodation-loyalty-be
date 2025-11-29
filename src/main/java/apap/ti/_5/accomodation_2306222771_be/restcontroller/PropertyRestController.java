package apap.ti._5.accomodation_2306222771_be.restcontroller;

import apap.ti._5.accomodation_2306222771_be.restdto.BaseResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.property.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.room.CreateRoomMaintenanceDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.roomtype.AddRoomTypesToPropertyRequestDTO;
import apap.ti._5.accomodation_2306222771_be.restservice.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.property.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.province.ProvinceResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.response.room.RoomMaintenanceResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.response.roomtype.RoomTypeResponseDTO;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/property")
public class PropertyRestController {

    public static final String CREATE_PROPERTY = "/create";
    public static final String UPDATE_PROPERTY = "/update";
    public static final String UPDATE_PROPERTY_DETAIL = "/update/{id}";
    public static final String DELETE_PROPERTY = "/delete/{id}";
    public static final String VIEW_PROPERTY = "/{id}";
    public static final String UPDATE_ROOM = "/updateroom/{propertyId}";
    public static final String UPDATE_ROOM_SUBMIT = "/updateroom";
    public static final String ROOM_MAINTENANCE = "/maintenance/add";
    public static final String PROVINCES = "/provinces";
    public static final String ROOM_TYPES_BY_PROPERTY = "/roomtypes/{propertyId}";

    private final PropertyRestService propertyRestService;
    private final RoomTypeRestService roomTypeRestService;
    private final RoomRestService roomRestService;

    public PropertyRestController(PropertyRestService propertyRestService, RoomTypeRestService roomTypeRestService, RoomRestService roomRestService) {
        this.propertyRestService = propertyRestService;
        this.roomTypeRestService = roomTypeRestService;
        this.roomRestService = roomRestService;
    }

    @GetMapping()
    public ResponseEntity<BaseResponseDTO<List<PropertyResponseDTO>>> getAllProperties(
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer activeStatus,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer province
        ) {

        var baseResponseDTO = new BaseResponseDTO<List<PropertyResponseDTO>>();

        List<PropertyResponseDTO> properties;

        if (type != null && activeStatus != null && search != null && province != null) {
            properties = propertyRestService.getPropertyByTypeAndActiveStatus(type, activeStatus);
        }

        else if (type != null) {
            properties = propertyRestService.getPropertyByType(type);
        }

        else if (activeStatus != null) {
            properties = propertyRestService.getPropertyByStatus(activeStatus);
        }

        else if (search != null) {
            properties = propertyRestService.getPropertyBySearch(search);
        }

        else if (province != null) {
            properties = propertyRestService.getPropertyByProvince(province);
        }

        else {
            properties = propertyRestService.getAllProperty();
        }

        baseResponseDTO.setData(properties);
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setMessage("Properties retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }
    
    @GetMapping(VIEW_PROPERTY)
    public ResponseEntity<BaseResponseDTO<PropertyDetailResponseDTO>> getPropertyById(
            @PathVariable String id,
            @RequestParam(required = false) LocalDate checkInDate,
            @RequestParam(required = false) LocalDate checkOutDate
    ) {
        var baseResponseDTO = new BaseResponseDTO<PropertyDetailResponseDTO>();
        try {
            PropertyDetailResponseDTO properties;
            
            properties = propertyRestService.getPropertyByIdAndRoomByDate(id, checkInDate, checkOutDate);

            if (properties == null) {
                baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
                baseResponseDTO.setMessage("Property not found or no available rooms");
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
            }

            baseResponseDTO.setData(properties);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Property retrieved successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
            
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping(CREATE_PROPERTY)
    public ResponseEntity<BaseResponseDTO<PropertyResponseDTO>> createProperty(@Valid @RequestBody CreatePropertyRequestDTO dto, BindingResult bindingResult) {
        var baseResponseDTO = new BaseResponseDTO<PropertyResponseDTO>();

        if (bindingResult.hasErrors()) {
            StringBuilder errorMessage = new StringBuilder("Validation failed: ");
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMessage.append(error.getField())
                           .append(" - ")
                           .append(error.getDefaultMessage())
                           .append("; ");
            }
            
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessage.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        PropertyResponseDTO propertyResponseDTO = propertyRestService.createPropertyWithRoomType(dto);
        baseResponseDTO.setData(propertyResponseDTO);
        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setMessage("Property created successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }

    @GetMapping(UPDATE_PROPERTY_DETAIL)
    public ResponseEntity<BaseResponseDTO<PropertyDetailUpdateResponseDTO>> updateProperty(@PathVariable String id) {
        var baseResponseDTO = new BaseResponseDTO<PropertyDetailUpdateResponseDTO>();

        try {
            PropertyDetailUpdateResponseDTO propertyDetail = propertyRestService.getPropertyDetailById(id);

            baseResponseDTO.setData(propertyDetail);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Property detail retrieved successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping(UPDATE_PROPERTY)
    public ResponseEntity<BaseResponseDTO<PropertyResponseDTO>> updateProperty(@Valid @RequestBody UpdatePropertyRequestDTO dto, BindingResult bindingResult) {
        var baseResponseDTO = new BaseResponseDTO<PropertyResponseDTO>();

        if (bindingResult.hasErrors()) {
            StringBuilder errorMessage = new StringBuilder("Validation failed: ");
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMessage.append(error.getField())
                           .append(" - ")
                           .append(error.getDefaultMessage())
                           .append("; ");
            }
            
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessage.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            PropertyResponseDTO propertyResponseDTO = propertyRestService.updatePropertyWithRoomType(dto);
            baseResponseDTO.setData(propertyResponseDTO);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Property updated successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping(DELETE_PROPERTY)
    public ResponseEntity<BaseResponseDTO<PropertyResponseDTO>> deleteProperty(@PathVariable String id) {
        var baseResponseDTO = new BaseResponseDTO<PropertyResponseDTO>();

        try {
            PropertyResponseDTO propertyResponseDTO = propertyRestService.deletePropertyById(id);
            baseResponseDTO.setData(propertyResponseDTO);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Property deleted successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping(UPDATE_ROOM)
    public ResponseEntity<BaseResponseDTO<PropertyDetailForRoomTypeDTO>> getUpdateRoomForm(@PathVariable String propertyId) {
        var baseResponseDTO = new BaseResponseDTO<PropertyDetailForRoomTypeDTO>();

        try {
            PropertyDetailForRoomTypeDTO propertyDetail = roomTypeRestService.getPropertyDetailForRoomType(propertyId);
            
            baseResponseDTO.setData(propertyDetail);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Property detail for room type retrieved successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping(UPDATE_ROOM_SUBMIT)
    public ResponseEntity<BaseResponseDTO<List<RoomTypeResponseDTO>>> addRoomTypesToProperty(
            @Valid @RequestBody AddRoomTypesToPropertyRequestDTO dto,
            BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<List<RoomTypeResponseDTO>>();

        if (bindingResult.hasErrors()) {
            StringBuilder errorMessage = new StringBuilder("Validation failed: ");
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMessage.append(error.getField())
                           .append(" - ")
                           .append(error.getDefaultMessage())
                           .append("; ");
            }
            
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessage.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            List<RoomTypeResponseDTO> createdRoomTypes = roomTypeRestService.addRoomTypesToProperty(dto.getPropertyId(), dto);
            
            baseResponseDTO.setData(createdRoomTypes);
            baseResponseDTO.setStatus(HttpStatus.CREATED.value());
            baseResponseDTO.setMessage("Room types added successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping(ROOM_MAINTENANCE)
    public ResponseEntity<BaseResponseDTO<RoomMaintenanceResponseDTO>> addRoomMaintenance(@Valid @RequestBody CreateRoomMaintenanceDTO dto, BindingResult bindingResult) {
        var baseResponseDTO = new BaseResponseDTO<RoomMaintenanceResponseDTO>();

        if (bindingResult.hasErrors()) {
            StringBuilder errorMessage = new StringBuilder("Validation failed: ");
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMessage.append(error.getField())
                           .append(" - ")
                           .append(error.getDefaultMessage())
                           .append("; ");
            }
            
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessage.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            RoomMaintenanceResponseDTO createdRoomMaintenance = roomRestService.createRoomMaintenance(dto);
            
            baseResponseDTO.setData(createdRoomMaintenance);
            baseResponseDTO.setStatus(HttpStatus.CREATED.value());
            baseResponseDTO.setMessage("Room maintenance added successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping(PROVINCES)
    public ResponseEntity<BaseResponseDTO<List<ProvinceResponseDTO>>> getAllProvinces() {
        var baseResponseDTO = new BaseResponseDTO<List<ProvinceResponseDTO>>();
        
        try {
            List<ProvinceResponseDTO> provinces = propertyRestService.getAllProvinces();
            
            baseResponseDTO.setData(provinces);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Provinces retrieved successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
            
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error retrieving provinces: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(ROOM_TYPES_BY_PROPERTY)
    public ResponseEntity<BaseResponseDTO<List<RoomTypeResponseDTO>>> getRoomTypesByProperty(@PathVariable String propertyId) {
        var baseResponseDTO = new BaseResponseDTO<List<RoomTypeResponseDTO>>();

        try {
            List<RoomTypeResponseDTO> roomTypes = roomTypeRestService.getRoomTypesByProperty(propertyId);

            baseResponseDTO.setData(roomTypes);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Room types retrieved successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
    }
}
