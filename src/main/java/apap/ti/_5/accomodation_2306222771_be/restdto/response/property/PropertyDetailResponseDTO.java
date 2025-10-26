package apap.ti._5.accomodation_2306222771_be.restdto.response.property;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import apap.ti._5.accomodation_2306222771_be.restdto.response.roomtype.RoomTypeWithRoomsResponseDTO;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyDetailResponseDTO {
    private String propertyId;
    private String propertyName;
    private String address;
    private String description;
    private int totalRoom;
    private int type;
    private String ownerName;
    private UUID ownerId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private int income;
    private List<RoomTypeWithRoomsResponseDTO> roomTypes;
    private int province;
}
