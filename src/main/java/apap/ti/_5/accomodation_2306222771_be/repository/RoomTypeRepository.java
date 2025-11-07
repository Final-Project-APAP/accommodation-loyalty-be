package apap.ti._5.accomodation_2306222771_be.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.accomodation_2306222771_be.model.RoomType;

import java.util.List;

public interface RoomTypeRepository extends JpaRepository<RoomType, String> {
    @Override
    List<RoomType> findAll();

    List<RoomType> findByPropertyPropertyId(String propertyId);

    List<RoomType> findByFloor(int floor);
}
