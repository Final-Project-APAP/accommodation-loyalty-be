package apap.ti._5.accomodation_2306222771_be.restdto.request.loyaltypoints;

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
public class AddLoyaltyPointsRequestDTO {
    @NotNull(message = "Customer ID is required")
    private UUID customerId;

    @NotNull(message = "Points are required")
    @Min(value = 1, message = "Points must be at least 1")
    private int points;
}
