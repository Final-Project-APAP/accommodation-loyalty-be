package apap.ti._5.accomodation_2306222771_be.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(name = "purchased_coupon")
public class PurchasedCoupon {
    @Id
    @GeneratedValue(generator = "system-uuid")
    @Column(name = "purchased_coupon_id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "code", nullable = false)
    private String code;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "coupon_id", nullable = false)
    private UUID couponId;

    @Column(name = "purchased_date", nullable = false, updatable = false)
    private LocalDateTime purchase;

    @Column(name = "updated_date", nullable = false)
    private LocalDateTime updatedDate;
}
