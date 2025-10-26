package apap.ti._5.accomodation_2306222771_be.restdto.response.room;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomResponseDTO {
    private String roomId;
    private String name;
    private Integer status;
}
