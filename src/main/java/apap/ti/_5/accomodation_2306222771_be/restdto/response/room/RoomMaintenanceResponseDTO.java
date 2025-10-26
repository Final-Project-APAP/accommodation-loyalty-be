package apap.ti._5.accomodation_2306222771_be.restdto.response.room;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomMaintenanceResponseDTO {
    private String roomId;
    private LocalDateTime maintenanceStart;
    private LocalDateTime maintenanceEnd;
}
