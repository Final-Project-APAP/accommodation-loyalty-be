package apap.ti._5.accomodation_2306222771_be.restservice;

import java.util.List;
import apap.ti._5.accomodation_2306222771_be.restdto.response.property.PropertyDetailForRoomTypeDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.response.roomtype.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.roomtype.*;
public interface RoomTypeRestService {

    PropertyDetailForRoomTypeDTO getPropertyDetailForRoomType(String propertyId);
    
    List<RoomTypeResponseDTO> addRoomTypesToProperty(String propertyId, AddRoomTypesToPropertyRequestDTO requestDTO);

    List<RoomTypeResponseDTO> getRoomTypesByProperty(String propertyId);
}
