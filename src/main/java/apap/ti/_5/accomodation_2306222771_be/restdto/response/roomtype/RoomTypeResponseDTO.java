package apap.ti._5.accomodation_2306222771_be.restdto.response.roomtype;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomTypeResponseDTO {
    private String roomTypeId;
    private String propertyId;
    private String name;
    private int capacity;
    private int unit;
    private String description;
    private int floor;
    private int price;
    private String facility;
}
