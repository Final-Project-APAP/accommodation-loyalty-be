package apap.ti._5.accomodation_2306222771_be.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.accomodation_2306222771_be.model.Room;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, String> {
    @Override
    List<Room> findAll();

    List<Room> findByRoomTypeRoomTypeId(String roomTypeId);

    List<Room> findByRoomType_Property_PropertyIdAndRoomType_Floor(String propertyId, int floor);

}
