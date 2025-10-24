package apap.ti._5.accomodation_2306222771_be.restservice;


import java.util.List;

import apap.ti._5.accomodation_2306222771_be.model.Property;
import apap.ti._5.accomodation_2306222771_be.restdto.response.property.*;

public interface PropertyRestService {
    List<PropertyResponseDTO> getAllProperty();

    int totalProperty();

    PropertyResponseDTO convertToDto(Property property);

    List<PropertyResponseDTO> getPropertyByType(int type);

    List<PropertyResponseDTO> getPropertyByStatus(int activeStatus);

    List<PropertyResponseDTO> getPropertyByTypeAndActiveStatus(int type, int activeStatus);

    List<PropertyResponseDTO> getPropertyById(String id);
}
