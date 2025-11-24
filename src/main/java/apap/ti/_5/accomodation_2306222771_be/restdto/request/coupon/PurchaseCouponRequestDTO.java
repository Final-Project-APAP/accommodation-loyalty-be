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
public class PurchaseCouponRequestDTO {
    @NotNull(message = "Customer ID is required")
    private UUID customerId;

    @NotNull(message = "Coupon ID is required")
    private UUID couponId;
}
