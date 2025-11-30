package apap.ti._5.accomodation_2306222771_be.restdto.request.coupon;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UseCouponRequestDTO {
    @NotBlank(message = "Coupon code is required")
    @Size(max = 100, message = "Coupon code must not exceed 100 characters")
    private String code;

    @NotNull(message = "Customer ID is required")
    private UUID customerId;
}
