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
import apap.ti._5.accomodation_2306222771_be.restdto.response.room.RoomResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.property.CreatePropertyRequestDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.property.UpdatePropertyRequestDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.roomtype.CreateRoomTypeRequestDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.roomtype.UpdateRoomTypeRequestDTO;

import org.springframework.stereotype.Service;

@Service
public class PropertyRestServiceImpl implements PropertyRestService {

    private final PropertyRepository propertyRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final RoomRepository roomRepository;
    private final AccommodationBookingRepository accommodationBookingRepository;

    public PropertyRestServiceImpl(PropertyRepository propertyRepository, RoomTypeRepository roomTypeRepository, RoomRepository roomRepository, AccommodationBookingRepository accommodationBookingRepository) {
        this.propertyRepository = propertyRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.roomRepository = roomRepository;
        this.accommodationBookingRepository = accommodationBookingRepository;
    }

    int counter = 1;

    @Override
    public List<PropertyResponseDTO> getAllProperty() {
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
        int totalRoom = request.getRoomTypes().stream()
                .mapToInt(CreateRoomTypeRequestDTO::getUnit)
                .sum();

        Property newProperty = Property.builder()
                .propertyId(generatePropertyId(request.getType(), request.getOwnerId()))
                .propertyName(request.getPropertyName())
                .type(request.getType())
                .address(request.getAddress())
                .province(request.getProvince())
                .description(request.getDescription())
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .listRoomType(new ArrayList<>())
                .ownerName(request.getOwnerName())
                .ownerId(request.getOwnerId())
                .income(0)
                .activeStatus(1)
                .totalRoom(totalRoom)
                .build();

        Property savedProperty = propertyRepository.save(newProperty);


        List<RoomType> roomTypes = new ArrayList<>();
        for (CreateRoomTypeRequestDTO roomTypeDTO : request.getRoomTypes()) {
            RoomType roomType = RoomType.builder()
                    .roomTypeId(generateRoomTypeId(getPropertyCounter(savedProperty.getPropertyId()), roomTypeDTO.getName(), roomTypeDTO.getFloor()))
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
                Room room = Room.builder()
                        .roomId(generateRoomId(savedProperty.getPropertyId(), generateRoomName(roomTypeDTO.getFloor(), i + 1)))
                        .name(String.format(generateRoomName(roomTypeDTO.getFloor(), i + 1)))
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

        if (existingProperty.getActiveStatus() == 0) {
            throw new RuntimeException("Property is not active");
        }

        existingProperty.setPropertyName(request.getPropertyName());
        existingProperty.setAddress(request.getAddress());
        existingProperty.setDescription(request.getDescription());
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
        if (hasActiveBookings(id)) {
            throw new RuntimeException("Cannot delete property. There are active bookings.");
        }

        Property property = propertyRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Property not found"));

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
            roomTypeRepository.delete(roomType);

        }
        property.setActiveStatus(0);
        propertyRepository.delete(property);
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

        String ownerIdSegment = ownerId.toString().split("-")[2].toUpperCase();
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
        long activeBookingsCount = accommodationBookingRepository
            .countActiveBookingsByPropertyId(propertyId, LocalDateTime.now());
        
        return activeBookingsCount > 0;
    }

    @Override
    public List<PropertyResponseDTO> getPropertyBySearch(String search) {
        return propertyRepository.findPropertyBySearch(search).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    @Override
    public PropertyDetailResponseDTO getPropertyByIdAndRoomByDate(String id, LocalDate checkIn, LocalDate checkOut) {
        Property property = propertyRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Property not found"));

        if (checkIn != null && checkOut != null) {
            // Validate dates
            if (checkIn.isAfter(checkOut)) {
                throw new RuntimeException("Check-in date must be before check-out date");
            }
            
            if (checkIn.isBefore(LocalDate.now())) {
                throw new RuntimeException("Check-in date must be in the future");
            }

            List<RoomType> availableRoomTypes = filterAvailableRoomsByDate(property.getListRoomType(), checkIn, checkOut);
            
            if (availableRoomTypes.isEmpty()) {
                throw new RuntimeException("No available rooms for the selected dates");
            }

            Property filteredProperty = Property.builder()
                    .propertyId(property.getPropertyId())
                    .propertyName(property.getPropertyName())
                    .type(property.getType())
                    .address(property.getAddress())
                    .province(property.getProvince())
                    .description(property.getDescription())
                    .activeStatus(property.getActiveStatus())
                    .totalRoom(countAvailableRooms(availableRoomTypes))
                    .listRoomType(availableRoomTypes)
                    .ownerName(property.getOwnerName())
                    .ownerId(property.getOwnerId())
                    .createdDate(property.getCreatedDate())
                    .updatedDate(property.getUpdatedDate())
                    .income(property.getIncome())
                    .build();

            return convertToDetailDto(filteredProperty);
        } else {
            return convertToDetailDto(property);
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

    private List<RoomType> filterAvailableRoomsByDate(List<RoomType> roomTypes, LocalDate checkIn, LocalDate checkOut) {
        List<RoomType> availableRoomTypes = new ArrayList<>();
        
        for (RoomType roomType : roomTypes) {
            List<Room> availableRooms = new ArrayList<>();
            
            for (Room room : roomType.getListRoom()) {
                if (isRoomAvailable(room, checkIn, checkOut)) {
                    availableRooms.add(room);
                }
            }
            
            if (!availableRooms.isEmpty()) {
                RoomType filteredRoomType = RoomType.builder()
                        .roomTypeId(roomType.getRoomTypeId())
                        .name(roomType.getName())
                        .price(roomType.getPrice())
                        .description(roomType.getDescription())
                        .capacity(roomType.getCapacity())
                        .facility(roomType.getFacility())
                        .floor(roomType.getFloor())
                        .property(roomType.getProperty())
                        .listRoom(availableRooms)
                        .build();
                
                availableRoomTypes.add(filteredRoomType);
            }
        }
        
        return availableRoomTypes;
    }

    private boolean isRoomAvailable(Room room, LocalDate checkIn, LocalDate checkOut) {
        if (room.getAvailabilityStatus() == 0 || room.getActiveRoom() == 0) {
            return false;
        }
        
        // Check maintenance period
        LocalDate maintenanceStart = room.getMaintenanceStart().toLocalDate();
        LocalDate maintenanceEnd = room.getMaintenanceEnd().toLocalDate();
        
        if (datesOverlap(checkIn, checkOut, maintenanceStart, maintenanceEnd)) {
            return false;
        }
        
        if (room.getListAccommodationBooking() != null) {
            for (AccommodationBooking booking : room.getListAccommodationBooking()) {

                if (booking.getStatus() == 0) {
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
}
