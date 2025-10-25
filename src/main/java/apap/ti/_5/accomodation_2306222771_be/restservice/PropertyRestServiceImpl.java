package apap.ti._5.accomodation_2306222771_be.restservice;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.property.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.roomtype.RoomTypeDetailResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.property.CreatePropertyRequestDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.property.UpdatePropertyRequestDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.roomtype.CreateRoomTypeRequestDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.roomtype.UpdateRoomTypeRequestDTO;

import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

@Service
public class PropertyRestServiceImpl implements PropertyRestService {

    private final PropertyRepository propertyRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final RoomRepository roomRepository;

    public PropertyRestServiceImpl(PropertyRepository propertyRepository, RoomTypeRepository roomTypeRepository, RoomRepository roomRepository) {
        this.propertyRepository = propertyRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.roomRepository = roomRepository;
    }

    int counter = 1;

    @PostConstruct
    public void createDummyData() {
        if (propertyRepository.count() == 0) {
            Property property1 = Property.builder()
                    .propertyId("PROP001")
                    .propertyName("Grand Hotel Jakarta")
                    .type(1) // 1 = Hotel
                    .address("Jl. MH Thamrin No. 1, Jakarta Pusat")
                    .province(1) // 1 = DKI Jakarta
                    .description("Luxury hotel in the heart of Jakarta with modern facilities")
                    .totalRoom(150)
                    .activeStatus(1) // 1 = Active
                    .income(25000000)
                    .ownerName("PT Grand Hotel Indonesia")
                    .ownerId(UUID.randomUUID())
                    .createdDate(LocalDateTime.now())
                    .updatedDate(LocalDateTime.now())
                    .build();

            Property property2 = Property.builder()
                    .propertyId("PROP002")
                    .propertyName("Bali Beach Resort")
                    .type(2) // 2 = Resort
                    .address("Jl. Pantai Kuta No. 88, Badung, Bali")
                    .province(2) // 2 = Bali
                    .description("Beachfront resort with stunning ocean views")
                    .totalRoom(75)
                    .activeStatus(1) // 1 = Active
                    .income(18000000)
                    .ownerName("Bali Resort Management")
                    .ownerId(UUID.randomUUID())
                    .createdDate(LocalDateTime.now())
                    .updatedDate(LocalDateTime.now())
                    .build();

            Property property3 = Property.builder()
                    .propertyId("PROP003")
                    .propertyName("Bandung Villa Collection")
                    .type(3) // 3 = Villa
                    .address("Jl. Raya Lembang No. 123, Bandung")
                    .province(3) // 3 = Jawa Barat
                    .description("Private villa collection in the cool mountains of Bandung")
                    .totalRoom(20)
                    .activeStatus(1) // 1 = Active
                    .income(12000000)
                    .ownerName("Villa Lembang Group")
                    .ownerId(UUID.randomUUID())
                    .createdDate(LocalDateTime.now())
                    .updatedDate(LocalDateTime.now())
                    .build();

            Property property4 = Property.builder()
                    .propertyId("PROP004")
                    .propertyName("Surabaya Budget Inn")
                    .type(1) // 1 = Hotel
                    .address("Jl. Pemuda No. 45, Surabaya")
                    .province(4) // 4 = Jawa Timur
                    .description("Affordable accommodation for business travelers")
                    .totalRoom(50)
                    .activeStatus(0) // 0 = Inactive
                    .income(5000000)
                    .ownerName("Budget Inn Chain")
                    .ownerId(UUID.randomUUID())
                    .createdDate(LocalDateTime.now())
                    .updatedDate(LocalDateTime.now())
                    .build();

            Property property5 = Property.builder()
                    .propertyId("PROP005")
                    .propertyName("Yogyakarta Heritage Hotel")
                    .type(1) // 1 = Hotel
                    .address("Jl. Malioboro No. 60, Yogyakarta")
                    .province(5) // 5 = DIY Yogyakarta
                    .description("Heritage hotel showcasing Javanese culture and architecture")
                    .totalRoom(80)
                    .activeStatus(1) // 1 = Active
                    .income(15000000)
                    .ownerName("Heritage Hospitality")
                    .ownerId(UUID.randomUUID())
                    .createdDate(LocalDateTime.now())
                    .updatedDate(LocalDateTime.now())
                    .build();

            propertyRepository.save(property1);
            propertyRepository.save(property2);
            propertyRepository.save(property3);
            propertyRepository.save(property4);
            propertyRepository.save(property5);

            System.out.println("Dummy properties data created successfully!");
        }
    }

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
    public List<PropertyResponseDTO> getPropertyById(String id) {

        List<PropertyResponseDTO> properties = new ArrayList<>(propertyRepository.findById(id).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList()));
        
        if (properties.isEmpty()) {
            return null;
        }
        return properties;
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
        int counter = 1;

        List<RoomType> roomTypes = new ArrayList<>();
        for (CreateRoomTypeRequestDTO roomTypeDTO : request.getRoomTypes()) {
            RoomType roomType = RoomType.builder()
                    .roomTypeId(generateRoomTypeId(counter++, roomTypeDTO.getName(), roomTypeDTO.getFloor()))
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

    @Override
    public PropertyResponseDTO updatePropertyWithRoomType(UpdatePropertyRequestDTO request) {
        Property existingProperty = propertyRepository.findById(request.getPropertyId()).orElseThrow(() -> new RuntimeException("Property not found"));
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
    public PropertyDetailResponseDTO getPropertyDetailById(String propertyId) {
            Property property = propertyRepository.findById(propertyId)
        .orElseThrow(() -> new RuntimeException("Property not found"));
    
    return PropertyDetailResponseDTO.builder()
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
}
