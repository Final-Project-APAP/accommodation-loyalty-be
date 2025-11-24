package apap.ti._5.accomodation_2306222771_be.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.accomodation_2306222771_be.model.LoyaltyPoints;
import java.util.UUID;

import java.util.List;

public interface LoyaltyPointsRepository extends JpaRepository<LoyaltyPoints, UUID> {
    LoyaltyPoints findByCustomerId(UUID customerId);
    List<LoyaltyPoints> findAll();
}
