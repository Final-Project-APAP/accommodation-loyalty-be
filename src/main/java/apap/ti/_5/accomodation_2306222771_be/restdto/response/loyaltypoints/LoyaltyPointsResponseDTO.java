package apap.ti._5.accomodation_2306222771_be.restdto.response.loyaltypoints;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoyaltyPointsResponseDTO {
    private UUID customerId;

    private int points;
}
