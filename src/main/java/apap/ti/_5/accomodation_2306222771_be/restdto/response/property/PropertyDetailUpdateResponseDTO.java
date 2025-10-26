package apap.ti._5.accomodation_2306222771_be.restdto.response.property;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import apap.ti._5.accomodation_2306222771_be.restdto.response.roomtype.RoomTypeDetailResponseDTO;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyDetailUpdateResponseDTO {
    private String propertyId;
    private String propertyName;
    private String address;
    private String description;
    private List<RoomTypeDetailResponseDTO> roomTypes;
}