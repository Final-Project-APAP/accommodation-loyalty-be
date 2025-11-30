package apap.ti._5.accomodation_2306222771_be.restdto.response.coupon;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchasedCouponResponseDTO {
    private UUID couponId;
    private String couponName;
    private String description;
    private int points;
    private int percentOff;
    private String code;
    private String purchasedDate;
    private String usedDate;
}
