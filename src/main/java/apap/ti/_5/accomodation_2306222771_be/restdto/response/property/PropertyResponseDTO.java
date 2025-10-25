package apap.ti._5.accomodation_2306222771_be.restdto.response.property;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropertyResponseDTO {
    private String propertyId;
    private String name;
    private int type;
    private int activeStatus;
    private int totalRoom;
}
