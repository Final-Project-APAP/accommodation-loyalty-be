package apap.ti._5.accomodation_2306222771_be.restdto.request.coupon;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCouponRequestDTO {
    @NotBlank(message = "Coupon name is required")
    @Size(max = 100, message = "Coupon name must not exceed 100 characters")
    private String couponName;

    @NotBlank(message = "Description is required")
    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;
    
    @NotNull(message = "Points is required")
    @Min(value = 1, message = "Points must be at least 1")
    private Integer points;
    
    @NotNull(message = "Percent off is required")
    @Min(value = 1, message = "Percent off must be at least 1")
    private Integer percentOff;
}
