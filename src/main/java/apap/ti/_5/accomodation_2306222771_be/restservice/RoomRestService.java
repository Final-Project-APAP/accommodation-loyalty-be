package apap.ti._5.accomodation_2306222771_be.restservice;

import apap.ti._5.accomodation_2306222771_be.model.Room;
import apap.ti._5.accomodation_2306222771_be.restdto.response.room.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.room.*;
public interface RoomRestService {

    RoomMaintenanceResponseDTO createRoomMaintenance(CreateRoomMaintenanceDTO requestDTO);
    
}
