package apap.ti._5.accomodation_2306222771_be.restdto.request.room;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateRoomMaintenanceDTO {
    @NotBlank(message = "Room ID is required")
    private String roomId;

    @NotNull(message = "Maintenance dates are required")
    private LocalDateTime maintenanceStart;

    @NotNull(message = "Maintenance dates are required")
    private LocalDateTime maintenanceEnd;
}
