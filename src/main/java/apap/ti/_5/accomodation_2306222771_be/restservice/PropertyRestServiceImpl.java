package apap.ti._5.accomodation_2306222771_be.restservice;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.property.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.roomtype.RoomTypeDetailResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.response.roomtype.RoomTypeWithRoomsResponseDTO;
import jakarta.transaction.Transactional;
import apap.ti._5.accomodation_2306222771_be.restdto.response.room.RoomResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.property.CreatePropertyRequestDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.property.UpdatePropertyRequestDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.roomtype.CreateRoomTypeRequestDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.roomtype.UpdateRoomTypeRequestDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.response.province.*;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.cache.annotation.Cacheable;
import lombok.extern.slf4j.Slf4j;
import apap.ti._5.accomodation_2306222771_be.security.jwt.JwtUtils;

@Service
@Slf4j
@Transactional
public class PropertyRestServiceImpl implements PropertyRestService {

    private final PropertyRepository propertyRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final RoomRepository roomRepository;
    private final AccommodationBookingRepository accommodationBookingRepository;
    private final WebClient.Builder webClientBuilder;

    public PropertyRestServiceImpl(PropertyRepository propertyRepository, RoomTypeRepository roomTypeRepository, RoomRepository roomRepository, AccommodationBookingRepository accommodationBookingRepository, WebClient.Builder webClientBuilder) {
        this.propertyRepository = propertyRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.roomRepository = roomRepository;
        this.accommodationBookingRepository = accommodationBookingRepository;
        this.webClientBuilder = webClientBuilder;
    }

    int counter = 1;

    @Override
    public List<PropertyResponseDTO> getAllProperty() {
        if (JwtUtils.isAccommodationOwner()) {
            UUID ownerId = JwtUtils.getCurrentUserId();
            List<PropertyResponseDTO> propertiesByOwner = new ArrayList<>(propertyRepository.findByOwnerId(ownerId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList()));
            
            if (propertiesByOwner.isEmpty()) {
                return null;
            }

            return propertiesByOwner;
        }

        List<PropertyResponseDTO> properties = new ArrayList<>(propertyRepository.findAll().stream()
            .map(this::convertToDto)
            .collect(Collectors.toList()));
        
        if (properties.isEmpty()) {
            return null;
        }

        return properties;
    }

    @Override
    public int totalProperty() {
        List <PropertyResponseDTO> listProperty = getAllProperty();
        if (listProperty == null) {
            return 0;
        }

        return listProperty.size();
    }

    @Override
    public PropertyResponseDTO convertToDto(Property property) {
        return PropertyResponseDTO.builder()
                .propertyId(property.getPropertyId())
                .name(property.getPropertyName())
                .type(property.getType())
                .activeStatus(property.getActiveStatus())
                .totalRoom(property.getTotalRoom())
                .build();
    }

    @Override
    public List<PropertyResponseDTO> getPropertyByType(int type) {
        List<PropertyResponseDTO> properties = new ArrayList<>(propertyRepository.findByType(type).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList()));
        
        if (properties.isEmpty()) {
            return null;
        }

        if (JwtUtils.isAccommodationOwner()) {
            UUID ownerId = JwtUtils.getCurrentUserId();
            properties = properties.stream()
                .filter(propertyDto -> {
                    Property property = propertyRepository.findById(propertyDto.getPropertyId()).get();
                    return property.getOwnerId().equals(ownerId);
                })
                .collect(Collectors.toList());
            
            if (properties.isEmpty()) {
                return null;
            }
        }

        return properties;
    }

    @Override
    public List<PropertyResponseDTO> getPropertyByProvince(int province) {
        List<PropertyResponseDTO> properties = new ArrayList<>(propertyRepository.findByProvince(province).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList()));
        
        if (properties.isEmpty()) {
            return null;
        }

        if (JwtUtils.isAccommodationOwner()) {
            UUID ownerId = JwtUtils.getCurrentUserId();
            properties = properties.stream()
                .filter(propertyDto -> {
                    Property property = propertyRepository.findById(propertyDto.getPropertyId()).get();
                    return property.getOwnerId().equals(ownerId);
                })
                .collect(Collectors.toList());
            
            if (properties.isEmpty()) {
                return null;
            }
        }

        return properties;
    }

    @Override
    public List<PropertyResponseDTO> getPropertyByStatus(int activeStatus) {
        List<PropertyResponseDTO> properties = new ArrayList<>(propertyRepository.findByActiveStatus(activeStatus).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList()));
        
        if (properties.isEmpty()) {
            return null;
        }

        if (JwtUtils.isAccommodationOwner()) {
            UUID ownerId = JwtUtils.getCurrentUserId();
            properties = properties.stream()
                .filter(propertyDto -> {
                    Property property = propertyRepository.findById(propertyDto.getPropertyId()).get();
                    return property.getOwnerId().equals(ownerId);
                })
                .collect(Collectors.toList());
            
            if (properties.isEmpty()) {
                return null;
            }
        }

        return properties;
    }

    @Override
    public List<PropertyResponseDTO> getPropertyByTypeAndActiveStatus(int type, int activeStatus) {
        List<PropertyResponseDTO> properties = new ArrayList<>(propertyRepository.findByTypeAndActiveStatus(type, activeStatus).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList()));
        
        if (properties.isEmpty()) {
            return null;
        }

        if (JwtUtils.isAccommodationOwner()) {
            UUID ownerId = JwtUtils.getCurrentUserId();
            properties = properties.stream()
                .filter(propertyDto -> {
                    Property property = propertyRepository.findById(propertyDto.getPropertyId()).get();
                    return property.getOwnerId().equals(ownerId);
                })
                .collect(Collectors.toList());
            
            if (properties.isEmpty()) {
                return null;
            }
        }

        return properties;
    }

    @Override
    public PropertyDetailResponseDTO getPropertyById(String id) {
        Property property = propertyRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Property not found"));

        Property filteredProperty = Property.builder()
                    .propertyId(property.getPropertyId())
                    .propertyName(property.getPropertyName())
                    .type(property.getType())
                    .address(property.getAddress())
                    .province(property.getProvince())
                    .description(property.getDescription())
                    .activeStatus(property.getActiveStatus())
                    .totalRoom(property.getTotalRoom())
                    .listRoomType(property.getListRoomType())
                    .ownerName(property.getOwnerName())
                    .ownerId(property.getOwnerId())
                    .createdDate(property.getCreatedDate())
                    .updatedDate(property.getUpdatedDate())
                    .income(property.getIncome())
                    .build();

        return convertToDetailDto(filteredProperty);
    }

    @Override
    public PropertyResponseDTO createPropertyWithRoomType(CreatePropertyRequestDTO request) {
        if (JwtUtils.isSuperAdmin() == false && JwtUtils.isAccommodationOwner() == false) {
            throw new RuntimeException("Access denied: Only accommodation owners and super admins can create properties");
        }

        int totalRoom = request.getRoomTypes().stream()
                .mapToInt(CreateRoomTypeRequestDTO::getUnit)
                .sum();

        UUID ownerId;

        if (JwtUtils.isSuperAdmin()) {
            ownerId = request.getOwnerId();
        } else {
            ownerId = JwtUtils.getCurrentUserId();
        }
        
        Property newProperty = Property.builder()
                .propertyId(UUID.randomUUID().toString())
                .propertyName(request.getPropertyName())
                .type(request.getType())
                .address(request.getAddress())
                .province(request.getProvince())
                .description(request.getDescription())
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .listRoomType(new ArrayList<>())
                .ownerName(request.getOwnerName())
                .ownerId(ownerId)
                .income(0)
                .activeStatus(1)
                .totalRoom(totalRoom)
                .build();

        Property savedProperty = propertyRepository.save(newProperty);

        checkForDuplicatesInRequest(request.getRoomTypes());

        List<RoomType> roomTypes = new ArrayList<>();
        
        for (CreateRoomTypeRequestDTO roomTypeDTO : request.getRoomTypes()) {
            int nextRoomNumber = getNextRoomNumberForFloor(savedProperty.getPropertyId(), roomTypeDTO.getFloor());
            
            RoomType roomType = RoomType.builder()
                    .roomTypeId(UUID.randomUUID().toString())
                    .name(roomTypeDTO.getName())
                    .price(roomTypeDTO.getPrice())
                    .description(roomTypeDTO.getDescription())
                    .capacity(roomTypeDTO.getCapacity())
                    .facility(roomTypeDTO.getFacility())
                    .floor(roomTypeDTO.getFloor())
                    .property(savedProperty)
                    .createdDate(LocalDateTime.now())
                    .updatedDate(LocalDateTime.now())
                    .listRoom(new ArrayList<>())
                    .build();
            
            RoomType savedRoomType = roomTypeRepository.save(roomType);

            List<Room> rooms = new ArrayList<>();
            for (int i = 0; i < roomTypeDTO.getUnit(); i++) {
                String roomName = String.valueOf(nextRoomNumber + i);
                
                Room room = Room.builder()
                        .roomId(UUID.randomUUID().toString())
                        .name(roomName)
                        .roomType(savedRoomType)
                        .createdDate(LocalDateTime.now())
                        .updatedDate(LocalDateTime.now())
                        .listAccommodationBooking(new ArrayList<>())
                        .availabilityStatus(1) // 1 = Available
                        .activeRoom(1)
                        .maintenanceStart(LocalDateTime.now())
                        .maintenanceEnd(LocalDateTime.now())
                        .build();
                rooms.add(room);
            }
            roomRepository.saveAll(rooms);
            roomType.getListRoom().addAll(rooms);
            roomTypes.add(savedRoomType);
        }
        savedProperty.getListRoomType().addAll(roomTypes);
        return convertToDto(savedProperty);
    }

    public int getPropertyCounter(String propertyId) {
        try {
            String[] parts = propertyId.split("-");
            if (parts.length > 0) {
                String counterStr = parts[parts.length - 1];
                return Integer.parseInt(counterStr);
            }
            return 0;
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid property ID format: " + propertyId);
        }
    }

    @Override
    public PropertyResponseDTO updatePropertyWithRoomType(UpdatePropertyRequestDTO request) {
        Property existingProperty = propertyRepository.findById(request.getPropertyId()).orElseThrow(() -> new RuntimeException("Property not found"));

        if (JwtUtils.isSuperAdmin() == false && JwtUtils.isAccommodationOwner() == false && JwtUtils.getCurrentUserId() != existingProperty.getOwnerId()) {
            throw new RuntimeException("Access denied: Only accommodation owners and super admins can update properties");
        }

        if (existingProperty.getActiveStatus() == 0) {
            throw new RuntimeException("Property is not active");
        }

        existingProperty.setPropertyName(request.getPropertyName());
        existingProperty.setAddress(request.getAddress());
        existingProperty.setDescription(request.getDescription());
        existingProperty.setProvince(request.getProvince());
        existingProperty.setType(request.getPropertyType());
        existingProperty.setUpdatedDate(LocalDateTime.now());

        // Update room types
        List<UpdateRoomTypeRequestDTO> roomTypeRequests = request.getRoomTypes();
        for (UpdateRoomTypeRequestDTO roomTypeRequest : roomTypeRequests) {
            RoomType existingRoomType = roomTypeRepository.findById(roomTypeRequest.getRoomTypeId()).orElseThrow(() -> new RuntimeException("Room type not found"));
            existingRoomType.setPrice(roomTypeRequest.getPrice());
            existingRoomType.setDescription(roomTypeRequest.getDescription());
            existingRoomType.setCapacity(roomTypeRequest.getCapacity());
            existingRoomType.setFacility(roomTypeRequest.getFacility());
            existingRoomType.setUpdatedDate(LocalDateTime.now());
            roomTypeRepository.save(existingRoomType);
        }

        Property savedProperty = propertyRepository.save(existingProperty);
        return convertToDto(savedProperty);
    }

    @Override
    public PropertyResponseDTO deletePropertyById(String id) {
        Property property = propertyRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Property not found"));

        if (JwtUtils.isSuperAdmin() == false && JwtUtils.isAccommodationOwner() == false) {
            throw new RuntimeException("Access denied: Only accommodation owners and super admins can update properties");
        }

        if (JwtUtils.isAccommodationOwner() && !property.getOwnerId().equals(JwtUtils.getCurrentUserId())) {
            throw new RuntimeException("Access denied: You do not own this property");
        }

        if (hasActiveBookings(id)) {
            throw new RuntimeException("Cannot delete property. There are active bookings.");
        }


        if (property.getActiveStatus() == 0) {
            throw new RuntimeException("Property is not active");
        }
        
        if (property.getListRoomType() == null) {
            return null;
        }
        
        for (RoomType roomType : property.getListRoomType()) {
            for (Room room : roomType.getListRoom()) {
                room.setActiveRoom(0);
                room.setAvailabilityStatus(0);
                roomRepository.delete(room);
            }
            // roomTypeRepository.delete(roomType);

        }
        property.setActiveStatus(0);
        // propertyRepository.delete(property);
        return convertToDto(property);
    }

    @Override
    public PropertyDetailUpdateResponseDTO getPropertyDetailById(String propertyId) {
        Property property = propertyRepository.findById(propertyId)
        .orElseThrow(() -> new RuntimeException("Property not found"));

        return PropertyDetailUpdateResponseDTO.builder()
            .propertyId(property.getPropertyId())
            .propertyName(property.getPropertyName())
            .address(property.getAddress())
            .description(property.getDescription())
            .roomTypes(property.getListRoomType().stream()
                .map(this::convertRoomTypeToDto)
                .collect(Collectors.toList()))
            .build();
    }

    private RoomTypeDetailResponseDTO convertRoomTypeToDto(RoomType roomType) {
        return RoomTypeDetailResponseDTO.builder()
            .roomTypeId(roomType.getRoomTypeId())
            .name(roomType.getName())
            .description(roomType.getDescription())
            .capacity(roomType.getCapacity())
            .price(roomType.getPrice())
            .facility(roomType.getFacility())
            .build();
    }

    private RoomTypeWithRoomsResponseDTO convertRoomTypeWithRoomToDto(RoomType roomType) {
        return RoomTypeWithRoomsResponseDTO.builder()
            .roomTypeId(roomType.getRoomTypeId())
            .name(roomType.getName())
            .description(roomType.getDescription())
            .price(roomType.getPrice())
            .rooms(roomType.getListRoom().stream()
                .map(this::convertRoomToDto)
                .collect(Collectors.toList()))
            .build();
    }

    private RoomResponseDTO convertRoomToDto(Room room) {
        return RoomResponseDTO.builder()
            .roomId(room.getRoomId())
            .name(room.getName())
            .status(room.getAvailabilityStatus())
            .build();
    }

    public String generatePropertyId(int type, UUID ownerId) {
        String typeCode;
        switch (type) {
            case 1:
                typeCode = "HOT"; // Hotel
                break;
            case 2:
                typeCode = "VIL"; // Villa
                break;
            case 3:
                typeCode = "APT"; // Apartment
                break;
            default:
                typeCode = "OTH"; // Other
                break;
        }

        String ownerIdSegment = ownerId.toString()
            .substring(ownerId.toString().length() - 4)
            .toUpperCase();

        int currentCount = counter++;

        String currentCountSegment;
        if (currentCount < 10) {
            currentCountSegment = "00" + currentCount;
        } else if (currentCount < 100) {
            currentCountSegment = "0" + currentCount;
        } else {
            currentCountSegment = String.valueOf(currentCount);
        }

        return String.format("%s-%s-%s", typeCode, ownerIdSegment, currentCountSegment);
    }

    @Override
    public String generateRoomTypeId(int counter, String roomTypeName, int floor) {
        String counterCode;
        if (counter < 10) {
            counterCode = "00" + counter;
        } else if (counter < 100) {
            counterCode = "0" + counter;
        } else {
            counterCode = String.valueOf(counter);
        }

        return String.format("%s-%s-%s", counterCode, roomTypeName, floor);
    }

    @Override
    public String generateRoomName(int floor, int number) {
        if (number >= 10) {
            return String.format("%d%d", floor, number);
        }
        return String.format("%d0%d", floor, number);
    }

    @Override
    public String generateRoomId(String propertyId, String roomName) {
        return String.format("%s-%s", propertyId, roomName);
    }

    public boolean hasActiveBookings(String propertyId) {
        LocalDateTime now = LocalDateTime.now();
        for (AccommodationBooking booking : accommodationBookingRepository.findAll()) {
            if (booking.getRoom().getRoomType().getProperty().getPropertyId().equals(propertyId)
                    && booking.getCheckOutDate().isAfter(now) && booking.getStatus() != 2) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<PropertyResponseDTO> getPropertyBySearch(String search) {
        List<PropertyResponseDTO> properties = propertyRepository.findPropertyBySearch(search).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());

        if (JwtUtils.isAccommodationOwner()) {
            UUID ownerId = JwtUtils.getCurrentUserId();
            properties = properties.stream()
                .filter(propertyDto -> {
                    Property property = propertyRepository.findById(propertyDto.getPropertyId()).get();
                    return property.getOwnerId().equals(ownerId);
                })
                .collect(Collectors.toList());
            
            if (properties.isEmpty()) {
                return null;
            }
        }

        return properties;
    }

    @Override
    @Transactional
    public PropertyDetailResponseDTO getPropertyByIdAndRoomByDate(String id, LocalDate checkIn, LocalDate checkOut) {
        Property property = propertyRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Property not found"));

        if (checkIn != null && checkOut != null) {
            log.info("Filtering rooms for property {} with dates: {} to {}", id, checkIn, checkOut);
            
            if (checkIn.isAfter(checkOut)) {
                throw new RuntimeException("Check-in date must be before check-out date");
            }
            
            if (checkIn.isBefore(LocalDate.now())) {
                throw new RuntimeException("Check-in date must be in the future");
            }

            updateRoomAvailabilityForFilter(property.getListRoomType(), checkIn, checkOut);
            
        } else {
            log.info("No date filter applied, resetting room availability to default");
            
            resetRoomAvailabilityToDefault(property.getListRoomType());
        }

        return convertToDetailDto(property);
    }

    @Transactional
    private void updateRoomAvailabilityForFilter(List<RoomType> roomTypes, LocalDate checkIn, LocalDate checkOut) {
        List<Room> roomsToUpdate = new ArrayList<>();
        
        for (RoomType roomType : roomTypes) {
            for (Room room : roomType.getListRoom()) {
                int newAvailabilityStatus;
                
                if (isRoomAvailable(room, checkIn, checkOut)) {
                    newAvailabilityStatus = 1;
                    log.info("Room {} is AVAILABLE for dates {} to {}", room.getRoomId(), checkIn, checkOut);
                } else {
                    newAvailabilityStatus = 0;
                    log.info("Room {} is NOT AVAILABLE for dates {} to {}", room.getRoomId(), checkIn, checkOut);
                }
                
                if (room.getAvailabilityStatus() != newAvailabilityStatus) {
                    room.setAvailabilityStatus(newAvailabilityStatus);
                    roomsToUpdate.add(room);
                    log.info("Updated room {} availability status to: {}", room.getRoomId(), newAvailabilityStatus);
                }
            }
        }
        
        if (!roomsToUpdate.isEmpty()) {
            roomRepository.saveAll(roomsToUpdate);
            log.info("Batch updated {} rooms availability status", roomsToUpdate.size());
        }
    }

    @Transactional
    private void resetRoomAvailabilityToDefault(List<RoomType> roomTypes) {
        List<Room> roomsToUpdate = new ArrayList<>();
        
        for (RoomType roomType : roomTypes) {
            for (Room room : roomType.getListRoom()) {
                int defaultStatus = room.getActiveRoom();
                
                if (room.getAvailabilityStatus() != defaultStatus) {
                    room.setAvailabilityStatus(defaultStatus);
                    roomsToUpdate.add(room);
                    log.info("Reset room {} availability to default: {}", room.getRoomId(), defaultStatus);
                }
            }
        }
        
        if (!roomsToUpdate.isEmpty()) {
            roomRepository.saveAll(roomsToUpdate);
            log.info("Batch reset {} rooms to default availability", roomsToUpdate.size());
        }
    }

    private PropertyDetailResponseDTO convertToDetailDto(Property property) {
        return PropertyDetailResponseDTO.builder()
                .propertyId(property.getPropertyId())
                .propertyName(property.getPropertyName())
                .type(property.getType())
                .address(property.getAddress())
                .province(property.getProvince())
                .description(property.getDescription())
                .totalRoom(countAvailableRooms(property.getListRoomType()))
                .type(property.getType())
                .ownerName(property.getOwnerName())
                .ownerId(property.getOwnerId())
                .createdAt(property.getCreatedDate())
                .updatedAt(property.getUpdatedDate())
                .income(property.getIncome())
                .roomTypes(property.getListRoomType().stream()
                    .map(this::convertRoomTypeWithRoomToDto)
                    .collect(Collectors.toList()))
                .build();
    }

    // private List<RoomType> filterAvailableRoomsByDate(List<RoomType> roomTypes, LocalDate checkIn, LocalDate checkOut) {
    //     List<RoomType> filteredRoomTypes = new ArrayList<>();
        
    //     for (RoomType roomType : roomTypes) {
    //         List<Room> allRooms = new ArrayList<>();
            
    //         for (Room room : roomType.getListRoom()) {
    //             if (isRoomAvailable(room, checkIn, checkOut)) {
    //                 room.setAvailabilityStatus(1);
    //             }
    //             else {
    //                 room.setAvailabilityStatus(0);
    //             }

    //             allRooms.add(room);
    //         }
            
    //         RoomType filteredRoomType = RoomType.builder()
    //                 .roomTypeId(roomType.getRoomTypeId())
    //                 .name(roomType.getName())
    //                 .price(roomType.getPrice())
    //                 .description(roomType.getDescription())
    //                 .capacity(roomType.getCapacity())
    //                 .facility(roomType.getFacility())
    //                 .floor(roomType.getFloor())
    //                 .property(roomType.getProperty())
    //                 .listRoom(allRooms)
    //                 .build();
                
    //             filteredRoomTypes.add(filteredRoomType);
            
    //     }

    //     return filteredRoomTypes;
    // }

    private boolean isRoomAvailable(Room room, LocalDate checkIn, LocalDate checkOut) {
        if (room.getActiveRoom() == 0) {
            return false;
        }
        
        LocalDate maintenanceStart = room.getMaintenanceStart().toLocalDate();
        LocalDate maintenanceEnd = room.getMaintenanceEnd().toLocalDate();
        
        if (datesOverlap(checkIn, checkOut, maintenanceStart, maintenanceEnd)) {
            return false;
        }
        
        if (room.getListAccommodationBooking() != null) {
            for (AccommodationBooking booking : room.getListAccommodationBooking()) {

                if (booking.getStatus() == 2) {
                    continue;
                }
                
                LocalDate bookingCheckIn = booking.getCheckInDate().toLocalDate();
                LocalDate bookingCheckOut = booking.getCheckOutDate().toLocalDate();
                
                if (datesOverlap(checkIn, checkOut, bookingCheckIn, bookingCheckOut)) {
                    return false;
                }
            }
        }
        
        return true;
    }

    private boolean datesOverlap(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        return start1.isBefore(end2) && end1.isAfter(start2);
    }

    private int countAvailableRooms(List<RoomType> roomTypes) {
        return roomTypes.stream()
                .mapToInt(roomType -> roomType.getListRoom().size())
                .sum();
    }

    @Override
    @Cacheable(value = "provinces", unless = "#result == null || #result.isEmpty()")
    public List<ProvinceResponseDTO> getAllProvinces() {
        log.info("Fetching provinces from external API");
        
        try {
            WebClient webClient = webClientBuilder.build();
            
            // ✅ Direct call ke wilayah.id API, return simple format
            String response = webClient
                    .get()
                    .uri("https://wilayah.id/api/provinces.json")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            
            if (response != null && response.contains("\"data\"")) {
                // ✅ Simple parsing - extract provinces manually
                List<ProvinceResponseDTO> provinces = parseProvincesFromJson(response);
                log.info("Successfully fetched {} provinces from external API", provinces.size());
                return provinces;
            } else {
                log.warn("Invalid response from external API, using fallback data");
                return getFallbackProvinces();
            }
            
        } catch (Exception e) {
            log.error("Error fetching provinces from external API: {}", e.getMessage(), e);
            return getFallbackProvinces();
        }
    }

    @Override
    public String getProvinceNameByCode(String code) {
        return getAllProvinces().stream()
                .filter(province -> province.getCode().equals(code))
                .findFirst()
                .map(ProvinceResponseDTO::getName)
                .orElse("Unknown Province");
    }

    // ✅ Simple JSON parsing (manual karena cuma butuh code dan name)
    private List<ProvinceResponseDTO> parseProvincesFromJson(String jsonResponse) {
        List<ProvinceResponseDTO> provinces = new ArrayList<>();
        
        try {
            // ✅ Simple string manipulation untuk extract data
            String dataSection = jsonResponse.substring(jsonResponse.indexOf("\"data\":") + 7);
            dataSection = dataSection.substring(dataSection.indexOf("[") + 1, dataSection.indexOf("]"));
            
            // Split by objects
            String[] provinceObjects = dataSection.split("\\},\\s*\\{");
            
            for (String provinceObj : provinceObjects) {
                // Clean up the string
                provinceObj = provinceObj.replace("{", "").replace("}", "").trim();
                
                String code = null;
                String name = null;
                
                // Extract code and name
                String[] fields = provinceObj.split(",");
                for (String field : fields) {
                    field = field.trim();
                    if (field.contains("\"code\"")) {
                        code = field.split(":")[1].trim().replace("\"", "");
                    } else if (field.contains("\"name\"")) {
                        name = field.split(":", 2)[1].trim().replace("\"", "");
                    }
                }
                
                if (code != null && name != null) {
                    provinces.add(new ProvinceResponseDTO(code, name));
                }
            }
            
        } catch (Exception e) {
            log.error("Error parsing JSON response: {}", e.getMessage());
            return getFallbackProvinces();
        }
        
        return provinces;
    }

    // ✅ Fallback data kalau API gagal
    private List<ProvinceResponseDTO> getFallbackProvinces() {
        log.info("Loading fallback province data");
        
        return List.of(
            new ProvinceResponseDTO("11", "Aceh"),
            new ProvinceResponseDTO("12", "Sumatera Utara"),
            new ProvinceResponseDTO("13", "Sumatera Barat"),
            new ProvinceResponseDTO("14", "Riau"),
            new ProvinceResponseDTO("15", "Jambi"),
            new ProvinceResponseDTO("16", "Sumatera Selatan"),
            new ProvinceResponseDTO("17", "Bengkulu"),
            new ProvinceResponseDTO("18", "Lampung"),
            new ProvinceResponseDTO("19", "Kepulauan Bangka Belitung"),
            new ProvinceResponseDTO("21", "Kepulauan Riau"),
            new ProvinceResponseDTO("31", "DKI Jakarta"),
            new ProvinceResponseDTO("32", "Jawa Barat"),
            new ProvinceResponseDTO("33", "Jawa Tengah"),
            new ProvinceResponseDTO("34", "DI Yogyakarta"),
            new ProvinceResponseDTO("35", "Jawa Timur"),
            new ProvinceResponseDTO("36", "Banten"),
            new ProvinceResponseDTO("51", "Bali"),
            new ProvinceResponseDTO("52", "Nusa Tenggara Barat"),
            new ProvinceResponseDTO("53", "Nusa Tenggara Timur"),
            new ProvinceResponseDTO("61", "Kalimantan Barat"),
            new ProvinceResponseDTO("62", "Kalimantan Tengah"),
            new ProvinceResponseDTO("63", "Kalimantan Selatan"),
            new ProvinceResponseDTO("64", "Kalimantan Timur"),
            new ProvinceResponseDTO("65", "Kalimantan Utara"),
            new ProvinceResponseDTO("71", "Sulawesi Utara"),
            new ProvinceResponseDTO("72", "Sulawesi Tengah"),
            new ProvinceResponseDTO("73", "Sulawesi Selatan"),
            new ProvinceResponseDTO("74", "Sulawesi Tenggara"),
            new ProvinceResponseDTO("75", "Gorontalo"),
            new ProvinceResponseDTO("76", "Sulawesi Barat"),
            new ProvinceResponseDTO("81", "Maluku"),
            new ProvinceResponseDTO("82", "Maluku Utara"),
            new ProvinceResponseDTO("91", "Papua"),
            new ProvinceResponseDTO("92", "Papua Barat")
        );
    }

    private void checkForDuplicatesInRequest(List<CreateRoomTypeRequestDTO> roomTypes) {
        for (int i = 0; i < roomTypes.size(); i++) {
            CreateRoomTypeRequestDTO current = roomTypes.get(i);
            
            for (int j = i + 1; j < roomTypes.size(); j++) {
                CreateRoomTypeRequestDTO other = roomTypes.get(j);
                
                if (current.getName().equalsIgnoreCase(other.getName()) && 
                    current.getFloor() == other.getFloor()) {
                    throw new RuntimeException(
                        String.format("Duplicate room type found in request: '%s' on floor %d appears multiple times", 
                            current.getName(), current.getFloor())
                    );
                }
            }
        }
    }

    private int getNextRoomNumberForFloor(String propertyId, int floor) {
        List<Room> existingRooms = roomRepository.findByRoomType_Property_PropertyIdAndRoomType_Floor(propertyId, floor);
        
        int maxRoomNumber = floor * 100;
        
        for (Room room : existingRooms) {
            try {
                int roomNumber = Integer.parseInt(room.getName());
                if (roomNumber > maxRoomNumber) {
                    maxRoomNumber = roomNumber;
                }
            } catch (NumberFormatException e) {
                continue;
            }
        }
        
        return maxRoomNumber + 1;
    }
}
