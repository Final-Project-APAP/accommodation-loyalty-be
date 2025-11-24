package apap.ti._5.accomodation_2306222771_be.restservice;


import java.util.List;
import java.util.UUID;
import java.time.LocalDate;

import apap.ti._5.accomodation_2306222771_be.model.Property;
import apap.ti._5.accomodation_2306222771_be.restdto.response.property.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.property.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.province.*;

public interface PropertyRestService {
    List<PropertyResponseDTO> getAllProperty();

    int totalProperty();

    PropertyResponseDTO convertToDto(Property property);

    List<PropertyResponseDTO> getPropertyByType(int type);

    List<PropertyResponseDTO> getPropertyByStatus(int activeStatus);

    List<PropertyResponseDTO> getPropertyByTypeAndActiveStatus(int type, int activeStatus);

    List<PropertyResponseDTO> getPropertyByProvince(int province);

    PropertyDetailResponseDTO getPropertyById(String id);

    PropertyResponseDTO createPropertyWithRoomType(CreatePropertyRequestDTO createPropertyRequestDTO);

    String generatePropertyId(int type, UUID ownerId);

    String generateRoomTypeId(int counter, String roomTypeName, int floor);

    String generateRoomName(int floor, int number);

    String generateRoomId(String propertyId, String roomName);

    PropertyResponseDTO updatePropertyWithRoomType(UpdatePropertyRequestDTO updatePropertyRequestDTO);

    PropertyDetailUpdateResponseDTO getPropertyDetailById(String propertyId);

    PropertyResponseDTO deletePropertyById(String id);

    List<PropertyResponseDTO> getPropertyBySearch(String search);

    PropertyDetailResponseDTO getPropertyByIdAndRoomByDate(String id, LocalDate checkIn, LocalDate checkOut);

    List<ProvinceResponseDTO> getAllProvinces();

    String getProvinceNameByCode(String code);
}
