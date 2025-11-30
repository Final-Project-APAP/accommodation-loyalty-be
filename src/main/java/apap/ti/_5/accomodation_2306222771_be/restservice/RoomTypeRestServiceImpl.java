package apap.ti._5.accomodation_2306222771_be.restservice;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import jakarta.transaction.Transactional;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.property.PropertyDetailForRoomTypeDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.response.roomtype.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.roomtype.*;
import apap.ti._5.accomodation_2306222771_be.security.jwt.JwtUtils;
import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class RoomTypeRestServiceImpl implements RoomTypeRestService {

    private final RoomTypeRepository roomTypeRepository;
    private final RoomRepository roomRepository;
    private final PropertyRepository propertyRepository;
    private final PropertyRestService propertyRestService;

    public RoomTypeRestServiceImpl(RoomTypeRepository roomTypeRepository, RoomRepository roomRepository, PropertyRepository propertyRepository, PropertyRestService propertyRestService) {
        this.roomTypeRepository = roomTypeRepository;
        this.roomRepository = roomRepository;
        this.propertyRepository = propertyRepository;
        this.propertyRestService = propertyRestService;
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
    public PropertyDetailForRoomTypeDTO getPropertyDetailForRoomType(String propertyId) {
        Property property = propertyRepository.findById(propertyId)
            .orElseThrow(() -> new RuntimeException("Property with ID " + propertyId + " not found"));

        return PropertyDetailForRoomTypeDTO.builder()
                .propertyId(property.getPropertyId())
                .propertyName(property.getPropertyName())
                .propertyType(property.getType())
                .build();
    }

    @Override
    @Transactional
    public List<RoomTypeResponseDTO> addRoomTypesToProperty(String propertyId, AddRoomTypesToPropertyRequestDTO requestDTO) {
        if (!JwtUtils.isSuperAdmin() && !JwtUtils.isAccommodationOwner()) {
            throw new RuntimeException("Access denied: Only accommodation owners and super admins can add room types to properties");
        }

       

        Property property = propertyRepository.findById(propertyId)
            .orElseThrow(() -> new RuntimeException("Property with ID " + propertyId + " not found"));

        UUID propertyOwnerId = property.getOwnerId();

        if (JwtUtils.isAccommodationOwner() && !JwtUtils.getCurrentUserId().equals(propertyOwnerId)) {
            throw new RuntimeException("Access denied: You do not own this property");
        }

        if (property.getActiveStatus() == 0) {
            throw new RuntimeException("Property is not active");
        }

        if (requestDTO.getRoomTypes() == null || requestDTO.getRoomTypes().isEmpty()) {
            throw new RuntimeException("Room types list cannot be empty");
        }

        checkForDuplicatesInRequest(requestDTO.getRoomTypes());

        checkForDuplicatesWithExisting(propertyId, requestDTO.getRoomTypes());

        List<RoomTypeResponseDTO> createdRoomTypes = new ArrayList<>();

        for (CreateRoomTypeRequestDTO roomTypeRequest : requestDTO.getRoomTypes()) {
            int nextRoomNumber = getNextRoomNumberForFloor(propertyId, roomTypeRequest.getFloor());

            RoomType roomType = RoomType.builder()
                    .roomTypeId(UUID.randomUUID().toString())
                    .name(roomTypeRequest.getName())
                    .price(roomTypeRequest.getPrice())
                    .description(roomTypeRequest.getDescription())
                    .capacity(roomTypeRequest.getCapacity())
                    .facility(roomTypeRequest.getFacility())
                    .floor(roomTypeRequest.getFloor())
                    .property(property)
                    .createdDate(LocalDateTime.now())
                    .updatedDate(LocalDateTime.now())
                    .build();

            RoomType savedRoomType = roomTypeRepository.save(roomType);

            List<Room> rooms = new ArrayList<>();
            for (int i = 0; i < roomTypeRequest.getUnit(); i++) {
                String roomName = String.valueOf(nextRoomNumber + i);
                
                Room room = Room.builder()
                        .roomId(propertyRestService.generateRoomId(property.getPropertyId(), roomName))
                        .name(roomName)
                        .roomType(savedRoomType)
                        .availabilityStatus(1)
                        .activeRoom(1)
                        .maintenanceStart(LocalDateTime.now())
                        .maintenanceEnd(LocalDateTime.now())
                        .createdDate(LocalDateTime.now())
                        .updatedDate(LocalDateTime.now())
                        .build();
                rooms.add(room);
            }

            roomRepository.saveAll(rooms);

            property.setTotalRoom(property.getTotalRoom() + roomTypeRequest.getUnit());

            RoomTypeResponseDTO responseDTO = RoomTypeResponseDTO.builder()
                    .roomTypeId(savedRoomType.getRoomTypeId())
                    .propertyId(savedRoomType.getProperty().getPropertyId())
                    .name(savedRoomType.getName())
                    .capacity(savedRoomType.getCapacity())
                    .unit(rooms.size())
                    .description(savedRoomType.getDescription())
                    .price(savedRoomType.getPrice())
                    .facility(savedRoomType.getFacility())
                    .floor(savedRoomType.getFloor())
                    .build();

            createdRoomTypes.add(responseDTO);
        }

        propertyRepository.save(property);
        return createdRoomTypes;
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

    private void checkForDuplicatesWithExisting(String propertyId, List<CreateRoomTypeRequestDTO> newRoomTypes) {
        List<RoomType> existingRoomTypes = roomTypeRepository.findByPropertyPropertyId(propertyId);
        
        for (CreateRoomTypeRequestDTO newRoomType : newRoomTypes) {
            for (RoomType existingRoomType : existingRoomTypes) {
                if (newRoomType.getName().equalsIgnoreCase(existingRoomType.getName()) && 
                    newRoomType.getFloor() == existingRoomType.getFloor()) {
                    throw new RuntimeException(
                        String.format("Room type '%s' on floor %d already exists in property %s", 
                            newRoomType.getName(), newRoomType.getFloor(), propertyId)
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

    @Override
    public List<RoomTypeResponseDTO> getRoomTypesByProperty(String propertyId) {
        List<RoomType> roomTypes = roomTypeRepository.findByPropertyPropertyId(propertyId);
        
        return roomTypes.stream()
                .map(roomType -> RoomTypeResponseDTO.builder()
                        .roomTypeId(roomType.getRoomTypeId())
                        .propertyId(roomType.getProperty().getPropertyId())
                        .name(roomType.getName())
                        .capacity(roomType.getCapacity())
                        .description(roomType.getDescription())
                        .price(roomType.getPrice())
                        .facility(roomType.getFacility())
                        .floor(roomType.getFloor())
                        .build())
                .toList();
    }
}
