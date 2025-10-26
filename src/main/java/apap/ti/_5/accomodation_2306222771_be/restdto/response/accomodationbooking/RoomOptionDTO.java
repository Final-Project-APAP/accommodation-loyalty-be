package apap.ti._5.accomodation_2306222771_be.restdto.response.accomodationbooking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomOptionDTO {
    private String roomId;
    private String name;
    private int availabilityStatus;
    private String roomTypeName;
    private int price;
}