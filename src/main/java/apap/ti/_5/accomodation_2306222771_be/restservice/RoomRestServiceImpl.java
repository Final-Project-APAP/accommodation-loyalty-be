package apap.ti._5.accomodation_2306222771_be.restservice;

import java.time.LocalDateTime;
import jakarta.transaction.Transactional;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.room.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.room.*;
import apap.ti._5.accomodation_2306222771_be.security.jwt.JwtUtils;

import org.springframework.stereotype.Service;

@Service
public class RoomRestServiceImpl implements RoomRestService {

    private final RoomRepository roomRepository;

    public RoomRestServiceImpl(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Override
    @Transactional
    public RoomMaintenanceResponseDTO createRoomMaintenance(CreateRoomMaintenanceDTO requestDTO) {
        if (JwtUtils.isCustomer()) {
            throw new RuntimeException("Access denied: Customers cannot schedule room maintenance");
        }

        boolean isMaintenanceDateValid = maintenanceDateChecker(requestDTO.getMaintenanceStart(), requestDTO.getMaintenanceEnd());

        if (!isMaintenanceDateValid) {
            throw new RuntimeException("Maintenance start date must be before end date");
        }

        Room room = roomRepository.findById(requestDTO.getRoomId())
            .orElseThrow(() -> new RuntimeException("Room with ID " + requestDTO.getRoomId() + " not found"));

        Property property = room.getRoomType().getProperty();

        if (JwtUtils.isAccommodationOwner() && !property.getOwnerId().equals(JwtUtils.getCurrentUserId())) {
            throw new RuntimeException("Access denied: You do not own this property");
        }
        
        if (room.getActiveRoom() == 0) {
            throw new RuntimeException("Room is not active");
        }

        for (AccommodationBooking booking : room.getListAccommodationBooking()) {
            LocalDateTime bookingCheckIn = booking.getCheckInDate();
            LocalDateTime bookingCheckOut = booking.getCheckOutDate();

            if (requestDTO.getMaintenanceStart().isBefore(bookingCheckOut) &&
                requestDTO.getMaintenanceEnd().isAfter(bookingCheckIn)) {
                throw new RuntimeException("Cannot schedule maintenance during active bookings");
            }
        }

        boolean isMaintenanceStartDateValid = maintenanceStartDateChecker(requestDTO.getMaintenanceStart(), room.getCreatedDate());

        if (!isMaintenanceStartDateValid) {
            throw new RuntimeException("Maintenance start date must be before created date");
        }

        LocalDateTime now = LocalDateTime.now();
        if (requestDTO.getMaintenanceStart().isBefore(now)) {
            throw new RuntimeException("Maintenance start date must be in the future");
        }

        room.setMaintenanceStart(requestDTO.getMaintenanceStart());
        room.setMaintenanceEnd(requestDTO.getMaintenanceEnd());
        room.setUpdatedDate(now);
        roomRepository.save(room);

        return RoomMaintenanceResponseDTO.builder()
                .roomId(room.getRoomId())
                .maintenanceStart(room.getMaintenanceStart())
                .maintenanceEnd(room.getMaintenanceEnd())
                .build();
    }
    
    public boolean maintenanceDateChecker (LocalDateTime startDate, LocalDateTime endDate) {
        return startDate.isBefore(endDate);
    }

    public boolean maintenanceStartDateChecker (LocalDateTime startDate, LocalDateTime createdDate) {
        return startDate.isAfter(createdDate);
    }
}
