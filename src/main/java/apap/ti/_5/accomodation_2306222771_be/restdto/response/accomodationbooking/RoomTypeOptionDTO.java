package apap.ti._5.accomodation_2306222771_be.restdto.response.accomodationbooking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomTypeOptionDTO {
    private String roomTypeId;
    private String name;
    private int price;
    private int capacity;
    private String facility;
    private int floor;
}