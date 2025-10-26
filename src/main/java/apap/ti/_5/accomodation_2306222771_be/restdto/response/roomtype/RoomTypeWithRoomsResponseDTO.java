package apap.ti._5.accomodation_2306222771_be.restdto.response.roomtype;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import apap.ti._5.accomodation_2306222771_be.restdto.response.room.RoomResponseDTO;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomTypeWithRoomsResponseDTO {
    private String roomTypeId;
    private String name;
    private String description;
    private Integer price;
    private List<RoomResponseDTO> rooms;
}
