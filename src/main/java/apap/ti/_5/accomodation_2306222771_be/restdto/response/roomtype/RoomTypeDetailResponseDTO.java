package apap.ti._5.accomodation_2306222771_be.restdto.response.roomtype;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomTypeDetailResponseDTO {
    private String roomTypeId;
    private String name;
    private String description;
    private Integer capacity;
    private Integer price;
    private String facility;
}