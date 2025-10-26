package apap.ti._5.accomodation_2306222771_be.restdto.response.accomodationbooking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAccommodationBookingDetailDTO {
    private String roomId;
    private String propertyId;
    private String roomTypeId;
    private String roomName;
}

