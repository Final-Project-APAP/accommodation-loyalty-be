package apap.ti._5.accomodation_2306222771_be.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.accomodation_2306222771_be.model.Property;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PropertyRepository extends JpaRepository<Property, String> {
    @Override
    List<Property> findAll();

    @Override
    Optional<Property> findById(String id);

    List<Property> findByTypeAndActiveStatus(int type, int activeStatus);

    List<Property> findByType(int type);

    List<Property> findByActiveStatus(int activeStatus);
}
