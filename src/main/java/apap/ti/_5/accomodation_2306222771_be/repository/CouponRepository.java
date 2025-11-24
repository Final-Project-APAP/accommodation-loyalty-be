package apap.ti._5.accomodation_2306222771_be.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.accomodation_2306222771_be.model.Coupon;
import java.util.UUID;

import java.util.List;
public interface CouponRepository extends JpaRepository<Coupon, UUID> {
    List <Coupon> findAll();
    
}
