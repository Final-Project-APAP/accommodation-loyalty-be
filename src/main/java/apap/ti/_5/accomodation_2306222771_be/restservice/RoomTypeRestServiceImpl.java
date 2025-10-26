package apap.ti._5.accomodation_2306222771_be.restservice;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import jakarta.transaction.Transactional;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.property.PropertyDetailForRoomTypeDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.response.roomtype.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.roomtype.*;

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
                .build();
    }

    @Override
    @Transactional
    public List<RoomTypeResponseDTO> addRoomTypesToProperty(String propertyId, AddRoomTypesToPropertyRequestDTO requestDTO) {
        Property property = propertyRepository.findById(propertyId)
            .orElseThrow(() -> new RuntimeException("Property with ID " + propertyId + " not found"));
        
        if (property.getActiveStatus() == 0) {
            throw new RuntimeException("Property is not active");
        }

        List<RoomTypeResponseDTO> createdRoomTypes = new ArrayList<>();

        for (CreateRoomTypeRequestDTO roomTypeRequest : requestDTO.getRoomTypes()) {
            RoomType roomType = RoomType.builder()
                    .roomTypeId(propertyRestService.generateRoomTypeId(getPropertyCounter(propertyId), roomTypeRequest.getName(), roomTypeRequest.getFloor()))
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
                Room room = Room.builder()
                        .roomId(propertyRestService.generateRoomId(property.getPropertyId(), propertyRestService.generateRoomName(roomTypeRequest.getFloor(), i + 1)))
                        .name(propertyRestService.generateRoomName(roomTypeRequest.getFloor(), i + 1))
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
}
