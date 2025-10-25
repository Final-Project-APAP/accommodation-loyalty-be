package apap.ti._5.accomodation_2306222771_be.restdto.request.property;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;
import java.util.List;

import apap.ti._5.accomodation_2306222771_be.restdto.request.roomtype.CreateRoomTypeRequestDTO;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePropertyRequestDTO {
    
    @NotBlank(message = "Property name is required")
    @Size(max = 100, message = "Property name must not exceed 100 characters")
    private String propertyName;
    
    @NotNull(message = "Type is required")
    @Min(value = 1, message = "Type must be at least 1")
    @Max(value = 3, message = "Type must not exceed 3")
    private Integer type;
    
    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;
    
    @NotNull(message = "Province is required")
    @Min(value = 1, message = "Province must be at least 1")
    private Integer province;
    
    @NotBlank(message = "Description is required")
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
    
    @NotBlank(message = "Owner name is required")
    @Size(max = 100, message = "Owner name must not exceed 100 characters")
    private String ownerName;
    
    @NotNull(message = "Owner ID is required")
    private UUID ownerId;

    @NotNull(message = "Room types are required")
    @NotEmpty(message = "At least one room type is required")
    @Valid
    private List<CreateRoomTypeRequestDTO> roomTypes;
}
