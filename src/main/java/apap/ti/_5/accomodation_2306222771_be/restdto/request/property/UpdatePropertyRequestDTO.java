package apap.ti._5.accomodation_2306222771_be.restdto.request.property;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

import apap.ti._5.accomodation_2306222771_be.restdto.request.roomtype.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdatePropertyRequestDTO {

    @NotNull(message = "Property ID is required")
    private String propertyId;
    
    @NotBlank(message = "Property name is required")
    @Size(max = 100, message = "Property name must not exceed 100 characters")
    private String propertyName;
    
    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;
    
    @NotBlank(message = "Description is required")
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @NotNull(message = "Property type is required")
    private int propertyType;

    @NotNull(message = "Province is required")
    private int province;

    @NotNull(message = "Room types are required")
    @NotEmpty(message = "At least one room type is required")
    @Valid
    private List<UpdateRoomTypeRequestDTO> roomTypes;
}
