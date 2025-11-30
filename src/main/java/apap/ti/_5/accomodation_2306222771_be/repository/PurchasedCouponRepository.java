package apap.ti._5.accomodation_2306222771_be.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.accomodation_2306222771_be.model.PurchasedCoupon;
import java.util.UUID;

import java.util.List;
public interface PurchasedCouponRepository extends JpaRepository<PurchasedCoupon, UUID> {
    List<PurchasedCoupon> findByCustomerId(UUID customerId);

    PurchasedCoupon findByCode(String code);
}
