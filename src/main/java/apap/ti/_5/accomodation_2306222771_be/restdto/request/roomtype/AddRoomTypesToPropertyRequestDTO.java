package apap.ti._5.accomodation_2306222771_be.restdto.request.roomtype;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddRoomTypesToPropertyRequestDTO {

    @NotBlank(message = "Property ID is required")
    private String propertyId;
    
    @NotNull(message = "Room types are required")
    @NotEmpty(message = "At least one room type is required")
    @Valid
    private List<CreateRoomTypeRequestDTO> roomTypes;
}