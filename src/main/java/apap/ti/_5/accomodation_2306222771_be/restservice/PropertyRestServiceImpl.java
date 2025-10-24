package apap.ti._5.accomodation_2306222771_be.restservice;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.property.PropertyResponseDTO;

import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

@Service
public class PropertyRestServiceImpl implements PropertyRestService {

    private final PropertyRepository propertyRepository;

    public PropertyRestServiceImpl(PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
    }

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
}
