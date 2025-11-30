package apap.ti._5.accomodation_2306222771_be.restservice;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.accomodationbooking.*;
import jakarta.transaction.Transactional;
import apap.ti._5.accomodation_2306222771_be.restdto.request.accommodationbooking.*;

import org.springframework.stereotype.Service;
import java.time.temporal.ChronoUnit;
import apap.ti._5.accomodation_2306222771_be.security.jwt.JwtUtils;

import java.util.UUID;

@Service
@Transactional
public class AccommodationBookingRestServiceImpl implements AccommodationBookingRestService {

    private final AccommodationBookingRepository accommodationBookingRepository;
    private final RoomRepository roomRepository;
    private final PropertyRepository propertyRepository;
    private final RoomTypeRepository roomTypeRepository;

    public AccommodationBookingRestServiceImpl(AccommodationBookingRepository accommodationBookingRepository, RoomRepository roomRepository, PropertyRepository propertyRepository, RoomTypeRepository roomTypeRepository) {
        this.accommodationBookingRepository = accommodationBookingRepository;
        this.roomRepository = roomRepository;
        this.propertyRepository = propertyRepository;
        this.roomTypeRepository = roomTypeRepository;
    }

    @Override
    public List<AccommodationBookingResponseDTO> getAllAccommodationBooking() {
        List<AccommodationBookingResponseDTO> bookings = new ArrayList<>();
        List<AccommodationBooking> listAccommodationBooking;

        if (JwtUtils.isSuperAdmin()) {
            listAccommodationBooking = accommodationBookingRepository.findAll();
        } else if (JwtUtils.isAccommodationOwner()) {
            UUID propertyOwnerId = JwtUtils.getCurrentUserId();
            listAccommodationBooking = accommodationBookingRepository.findByPropertyOwnerId(propertyOwnerId);
        } else {
            UUID customerId = JwtUtils.getCurrentUserId();
            listAccommodationBooking = accommodationBookingRepository.findByCustomerIdOrderByCreatedDateDesc(customerId);
        }
        for (AccommodationBooking accommodationBooking : listAccommodationBooking) {
            bookings.add(convertToDto(accommodationBooking));
        }

        if (bookings.isEmpty()) {
            return null;
        }

        return bookings;
    }

    @Override
    public int totalAccommodationBooking() {
        List <AccommodationBooking> listAccommodationBooking = accommodationBookingRepository.findAll();

        if (listAccommodationBooking == null) {
            return 0;
        }

        return listAccommodationBooking.size();
    }

    @Override
    public AccommodationBookingResponseDTO convertToDto(AccommodationBooking accommodationBooking) {
        if (accommodationBooking == null) {
            return null;
        }

        return AccommodationBookingResponseDTO.builder()
                .bookingId(accommodationBooking.getBookingId())
                .propertyName(getPropertyFromRoom(accommodationBooking.getRoom()).getPropertyName())
                .roomName(accommodationBooking.getRoom().getName())
                .checkInDate(accommodationBooking.getCheckInDate())
                .checkOutDate(accommodationBooking.getCheckOutDate())
                .totalPrice(accommodationBooking.getTotalPrice())
                .status(accommodationBooking.getStatus())
                .build();
    }

    public Property getPropertyFromRoom(Room room) {
        return room.getRoomType().getProperty();
    }

    @Override
    public List<AccommodationBookingResponseDTO> getAccommodationBookingBySearch(String search) {
        List<AccommodationBookingResponseDTO> bookings = accommodationBookingRepository.findBookingBySearch(search).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
        
        if (JwtUtils.isAccommodationOwner()) {
            UUID ownerId = JwtUtils.getCurrentUserId();
            bookings = bookings.stream()
                .filter(booking -> {
                    AccommodationBooking ab = accommodationBookingRepository.findByBookingId(booking.getBookingId()).get();
                    Property property = getPropertyFromRoom(ab.getRoom());
                    return property.getOwnerId().equals(ownerId);
                })
                .collect(Collectors.toList());
        }
        return bookings;
    }

    @Override
    public List<AccommodationBookingResponseDTO> getAccommodationBookingByStatus(int status) {
        List<AccommodationBookingResponseDTO> bookings = accommodationBookingRepository.findByStatus(status)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        if (JwtUtils.isAccommodationOwner()) {
            UUID ownerId = JwtUtils.getCurrentUserId();
            bookings = bookings.stream()
                .filter(booking -> {
                    AccommodationBooking ab = accommodationBookingRepository.findByBookingId(booking.getBookingId()).get();
                    Property property = getPropertyFromRoom(ab.getRoom());
                    return property.getOwnerId().equals(ownerId);
                })
                .collect(Collectors.toList());
        }
        return bookings;
    }

    @Override
    public List<AccommodationBookingResponseDTO> getAccommodationBookingByStatusAndSearch(int status, String bookingId) {
        List<AccommodationBookingResponseDTO> bookings = accommodationBookingRepository.findByStatusAndBookingId(status, bookingId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        if (JwtUtils.isAccommodationOwner()) {
            UUID ownerId = JwtUtils.getCurrentUserId();
            bookings = bookings.stream()
                .filter(booking -> {
                    AccommodationBooking ab = accommodationBookingRepository.findByBookingId(booking.getBookingId()).get();
                    Property property = getPropertyFromRoom(ab.getRoom());
                    return property.getOwnerId().equals(ownerId);
                })
                .collect(Collectors.toList());
        }
        return bookings;
    }

    @Override
    public AccommodationBookingDetailResponseDTO getAccommodationBookingDetailByBookingId(String bookingId) {
        AccommodationBooking accommodationBooking = accommodationBookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Accommodation Booking with ID " + bookingId + " not found"));

        return convertToDetailDto(accommodationBooking);
    }

    AccommodationBookingDetailResponseDTO convertToDetailDto(AccommodationBooking accommodationBooking) {
        if (accommodationBooking == null) {
            return null;
        }

        return AccommodationBookingDetailResponseDTO.builder()
                .bookingId(accommodationBooking.getBookingId())
                .propertyName(getPropertyFromRoom(accommodationBooking.getRoom()).getPropertyName())
                .roomName(accommodationBooking.getRoom().getName())
                .checkInDate(accommodationBooking.getCheckInDate())
                .checkOutDate(accommodationBooking.getCheckOutDate())
                .totalDays(accommodationBooking.getTotalDays())
                .totalPrice(accommodationBooking.getTotalPrice())
                .bookingStatus(accommodationBooking.getStatus())
                .customerName(accommodationBooking.getCustomerName())
                .customerEmail(accommodationBooking.getCustomerEmail())
                .customerPhone(accommodationBooking.getCustomerPhone())
                .customerId(accommodationBooking.getCustomerId())
                .createdAt(accommodationBooking.getCreatedDate())
                .updatedAt(accommodationBooking.getUpdatedAt())
                .isBreakfast(accommodationBooking.isBreakfast())
                .refund(accommodationBooking.getRefund())
                .extraPay(accommodationBooking.getExtraPay())
                .capacity(accommodationBooking.getCapacity())
                .build();
    }

    @Override
    public List<PropertyOptionDTO> getAvailableProperties() {
        List<Property> properties = propertyRepository.findByActiveStatus(1);
        return properties.stream()
                .map(property -> PropertyOptionDTO.builder()
                        .propertyId(property.getPropertyId())
                        .propertyName(property.getPropertyName())
                        .address(property.getAddress())
                        .type(property.getType())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<RoomTypeOptionDTO> getRoomTypesByProperty(String propertyId) {
        List<RoomType> roomTypes = roomTypeRepository.findByPropertyPropertyId(propertyId);
        return roomTypes.stream()
                .map(roomType -> RoomTypeOptionDTO.builder()
                        .roomTypeId(roomType.getRoomTypeId())
                        .name(roomType.getName())
                        .price(roomType.getPrice())
                        .capacity(roomType.getCapacity())
                        .facility(roomType.getFacility())
                        .floor(roomType.getFloor())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<RoomOptionDTO> getAvailableRooms(String roomTypeId, LocalDate checkIn, LocalDate checkOut, String excludeBookingId) {
        List<Room> rooms = roomRepository.findByRoomTypeRoomTypeId(roomTypeId);
        RoomOptionDTO roomById = accommodationBookingRepository.findByBookingId(excludeBookingId)
                .map(accommodationBooking -> RoomOptionDTO.builder()
                        .roomId(accommodationBooking.getRoom().getRoomId())
                        .name(accommodationBooking.getRoom().getName())
                        .availabilityStatus(accommodationBooking.getRoom().getAvailabilityStatus())
                        .price(accommodationBooking.getRoom().getRoomType().getPrice())
                        .roomTypeName(accommodationBooking.getRoom().getRoomType().getName())
                        .build())
                .orElse(null);

        List <RoomOptionDTO> availableRooms = rooms.stream()
                .filter(room -> isRoomAvailable(room, checkIn, checkOut))
                .map(room -> RoomOptionDTO.builder()
                        .roomId(room.getRoomId())
                        .name(room.getName())
                        .availabilityStatus(room.getAvailabilityStatus())
                        .price(room.getRoomType().getPrice())
                        .roomTypeName(room.getRoomType().getName())
                        .build())
                .collect(Collectors.toList());

        if (roomById != null) {
            availableRooms.add(roomById);
        }

        return availableRooms;
    }

    private boolean isRoomAvailable(Room room, LocalDate checkIn, LocalDate checkOut) {
        if (room.getActiveRoom() == 0) {
            return false;
        }
        
        // Check maintenance period
        LocalDate maintenanceStart = room.getMaintenanceStart().toLocalDate();
        LocalDate maintenanceEnd = room.getMaintenanceEnd().toLocalDate();
        
        if (datesOverlap(checkIn, checkOut, maintenanceStart, maintenanceEnd)) {
            return false;
        }
        
        if (room.getListAccommodationBooking() != null) {
            for (AccommodationBooking booking : room.getListAccommodationBooking()) {

                if (booking.getStatus() == 2) {
                    continue;
                }
                
                LocalDate bookingCheckIn = booking.getCheckInDate().toLocalDate();
                LocalDate bookingCheckOut = booking.getCheckOutDate().toLocalDate();
                
                if (datesOverlap(checkIn, checkOut, bookingCheckIn, bookingCheckOut)) {
                    return false;
                }
            }
        }
        
        return true;
    }

    private boolean datesOverlap(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        return start1.isBefore(end2) && end1.isAfter(start2);
    }

    @Override
    @Transactional
    public AccommodationBookingResponseDTO createBooking(CreateAccommodationBookingRequestDTO dto) {
        if (JwtUtils.isCustomer() == false) {
            throw new RuntimeException("You are not a customer");
        }

        RoomType roomType = roomTypeRepository.findById(dto.getRoomTypeId())
            .orElseThrow(() -> new RuntimeException("Room Type with ID " + dto.getRoomTypeId() + " not found"));
    
        Room room = roomRepository.findById(dto.getRoomId())
            .orElseThrow(() -> new RuntimeException("Room with ID " + dto.getRoomId() + " not found"));

        if (roomType.getProperty().getActiveStatus() == 0) {
            throw new RuntimeException("Property with ID " + roomType.getProperty().getPropertyId() + " is not active");
        }

        if (dto.getCheckIn().isAfter(dto.getCheckOut()) || dto.getCheckIn().isEqual(dto.getCheckOut())) {
            throw new RuntimeException("Check-in date must be before check-out date");
        }

        if (dto.getCapacity() > roomType.getCapacity()) {
            throw new RuntimeException("Requested capacity exceeds room type capacity");
        }

        if (!isRoomAvailable(room, dto.getCheckIn(), dto.getCheckOut())) {
            throw new RuntimeException("Room with ID " + dto.getRoomId() + " is not available for the selected dates");
        }

        int price = roomType.getPrice();
        LocalDateTime checkIn = dto.getCheckIn().atTime(14, 0);
        LocalDateTime checkOut = dto.getCheckOut().atTime(12, 0);

        int breakfastPay = 0;
        int totalDays = (int) ChronoUnit.DAYS.between(checkIn.toLocalDate(), checkOut.toLocalDate());

        if (dto.getBreakfast() == true) {
            breakfastPay += 50000*totalDays;
        }

        AccommodationBooking accommodationBooking = AccommodationBooking.builder()
                .bookingId(UUID.randomUUID().toString())
                .checkInDate(checkIn)
                .checkOutDate(checkOut)
                .status(0)
                .customerId(dto.getCustomerId())
                .customerName(dto.getCustomerName())
                .customerEmail(dto.getCustomerEmail())
                .customerPhone(dto.getCustomerPhone())
                .isBreakfast(dto.getBreakfast())
                .refund(0)
                .capacity(dto.getCapacity())
                .room(room)
                .createdDate(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .extraPay(0)
                .totalDays(totalDays)
                .totalPrice(totalDays * price + breakfastPay)
                .build();

        accommodationBookingRepository.save(accommodationBooking);

        return convertToDto(accommodationBooking);
    }

    @Override
    public CreateAccommodationBookingDetailDTO getRoomDetail(String roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room with ID " + roomId + " not found"));

        return CreateAccommodationBookingDetailDTO.builder()
                .roomId(room.getRoomId())
                .propertyId(room.getRoomType().getProperty().getPropertyId())
                .roomTypeId(room.getRoomType().getRoomTypeId())
                .roomName(room.getName())
                .build();
    }

    // public String generateBookingId(String roomId, LocalDateTime createdDate) {
    //     String roomPart1 = roomId.split("-")[2];
    //     String roomPart2 = roomId.split("-")[3];
    //     String datePart = createdDate.getYear() + "-" + String.format("%02d", createdDate.getMonthValue()) + "-" + String.format("%02d", createdDate.getDayOfMonth()) +
    //             "-" + String.format("%02d", createdDate.getHour()) + ":" + String.format("%02d", createdDate.getMinute()) + ":" + String.format("%02d", createdDate.getSecond());

    //     String result = "BOOK-" + roomPart1 + "-"  + roomPart2 + "-" + datePart;

    //     return result;
    // }

    @Override
    @Transactional
    public AccommodationBookingDetailResponseDTO updateAccommodationBooking(UpdateAccommodationBookingRequestDTO dto) {
        if (JwtUtils.isCustomer() == false) {
            throw new RuntimeException("You are not a customer");
        }

        AccommodationBooking accommodationBooking = accommodationBookingRepository.findByBookingId(dto.getBookingId()).get();

        if (accommodationBooking == null) {
            throw new RuntimeException("Accommodation Booking with ID " + dto.getBookingId() + " not found");
        }

        if (!JwtUtils.getCurrentUserId().equals(accommodationBooking.getCustomerId())) {
            throw new RuntimeException("You are not a customer");
        }

        if (accommodationBooking.getStatus() != 0) {
            throw new RuntimeException("Accommodation Booking with ID " + dto.getBookingId() + " cannot be updated because its status is not pending");
        }

        if (accommodationBooking.getRefund() != 0 || accommodationBooking.getExtraPay() != 0) {
            throw new RuntimeException("Accommodation Booking with ID " + dto.getBookingId() + " cannot be updated because it has refund or extra pay");
        }
        
        RoomType roomType = roomTypeRepository.findById(dto.getRoomTypeId())
            .orElseThrow(() -> new RuntimeException("Room Type with ID " + dto.getRoomTypeId() + " not found"));
    
        Room newRoom = roomRepository.findById(dto.getRoomId())
            .orElseThrow(() -> new RuntimeException("Room with ID " + dto.getRoomId() + " not found"));

        if (dto.getCheckIn().isAfter(dto.getCheckOut()) || dto.getCheckIn().isEqual(dto.getCheckOut())) {
            throw new RuntimeException("Check-in date must be before check-out date");
        }

        if (dto.getCapacity() > roomType.getCapacity()) {
            throw new RuntimeException("Requested capacity exceeds room type capacity");
        }

        String finalBookingId = accommodationBooking.getBookingId();

        Room oldRoom = roomRepository.findById(accommodationBooking.getRoom().getRoomId()).get();
        if (!oldRoom.getRoomId().equals(newRoom.getRoomId())) {

            if (newRoom.getAvailabilityStatus() == 0) {
                throw new RuntimeException("Room with ID " + dto.getRoomId() + " is not available");
            }
            // Different room - update availability
            oldRoom.setAvailabilityStatus(1);
            roomRepository.save(oldRoom);

            newRoom.setAvailabilityStatus(0);
            roomRepository.save(newRoom);

            String newBookingId = accommodationBooking.getBookingId().split("-", 4)[0] + "-" +
                    newRoom.getRoomId().split("-")[2] + "-" +
                    newRoom.getRoomId().split("-")[3] + "-" +
                    accommodationBooking.getBookingId().split("-", 4)[3];

            finalBookingId = newBookingId;
        }

        int price = roomType.getPrice();
        LocalDateTime checkIn = dto.getCheckIn().atTime(14, 0);
        LocalDateTime checkOut = dto.getCheckOut().atTime(12, 0);

        int breakfastPay = 0;
        int extraPay = 0;
        int refund = 0;
        int totalDays = (int) ChronoUnit.DAYS.between(checkIn.toLocalDate(), checkOut.toLocalDate());
        int status = accommodationBooking.getStatus();

        if (dto.getBreakfast() == true) {
            breakfastPay += 50000*totalDays;
        }

        if (accommodationBooking.getStatus() == 1) {
            int newTotalPrice = totalDays * price + breakfastPay;
            int oldTotalPrice = accommodationBooking.getTotalPrice();
            
            if (newTotalPrice > oldTotalPrice) {
                // Harga naik → butuh extra payment
                extraPay = newTotalPrice - oldTotalPrice;
                status = 0; // Kembali ke waiting payment
            } 
            else if (newTotalPrice < oldTotalPrice) {
                // Harga turun → ada refund
                // refund = oldTotalPrice - newTotalPrice;
                // status = 3; // Request refund
            }
            // Jika sama, tidak ada perubahan
        }

        accommodationBooking.setBookingId(finalBookingId);
        accommodationBooking.setCheckInDate(checkIn);
        accommodationBooking.setCheckOutDate(checkOut);
        accommodationBooking.setStatus(status);
        accommodationBooking.setCustomerId(dto.getCustomerId());
        accommodationBooking.setCustomerName(dto.getCustomerName());
        accommodationBooking.setCustomerEmail(dto.getCustomerEmail());
        accommodationBooking.setCustomerPhone(dto.getCustomerPhone());
        accommodationBooking.setBreakfast(dto.getBreakfast());
        accommodationBooking.setRefund(refund);
        accommodationBooking.setCapacity(dto.getCapacity());
        accommodationBooking.setRoom(newRoom);
        accommodationBooking.setUpdatedAt(LocalDateTime.now());
        accommodationBooking.setExtraPay(extraPay);
        accommodationBooking.setTotalDays(totalDays);
        accommodationBooking.setTotalPrice(totalDays * price + breakfastPay);

        accommodationBookingRepository.save(accommodationBooking);

        return convertToDetailDto(accommodationBooking);
    }

    @Override
    public AccommodationBookingDetailResponseDTO payAccommodationBooking(PaymentStatusAccommodationBookingDTO dto) {
        AccommodationBooking accommodationBooking = accommodationBookingRepository.findByBookingId(dto.getBookingAccommmodationId()).get();

        if (accommodationBooking == null) {
            throw new RuntimeException("Accommodation Booking with ID " + dto.getBookingAccommmodationId() + " not found");
        }

        if (accommodationBooking.getStatus() != 0) {
            throw new RuntimeException("Accommodation Booking with ID " + dto.getBookingAccommmodationId() + " cannot be paid because its status is not pending");
        }

        int income = 0;

        if (accommodationBooking.getExtraPay() > 0) { //kalo udah bayar sebelumnya, update, mau bayar lagi cm bayar extra pay
            income += accommodationBooking.getExtraPay();
        } 

        else {
            income += accommodationBooking.getTotalPrice(); //kalo belom pernah bayar
        }

        Property property = getPropertyFromRoom(accommodationBooking.getRoom());
        int propertyIncome = property.getIncome();
        property.setIncome(propertyIncome + income);
        accommodationBooking.setStatus(1);
        accommodationBooking.setExtraPay(0);
        accommodationBooking.setUpdatedAt(LocalDateTime.now());
        accommodationBookingRepository.save(accommodationBooking);
        propertyRepository.save(property);
        return convertToDetailDto(accommodationBooking);
    }

    @Override
    public AccommodationBookingDetailResponseDTO cancelAccommodationBooking(PaymentStatusAccommodationBookingDTO dto) {
        AccommodationBooking accommodationBooking = accommodationBookingRepository.findByBookingId(dto.getBookingAccommmodationId()).get();

        if (accommodationBooking == null) {
            throw new RuntimeException("Accommodation Booking with ID " + dto.getBookingAccommmodationId() + " not found");
        }

        Room room = accommodationBooking.getRoom();
        room.setAvailabilityStatus(1); // Free up the room
        roomRepository.save(room);

        Property property = getPropertyFromRoom(accommodationBooking.getRoom());
        int propertyIncome = property.getIncome();

        // property.setIncome(propertyIncome + accommodationBooking.getExtraPay() - (accommodationBooking.getTotalPrice() + accommodationBooking.getRefund()));
        if (accommodationBooking.getStatus() == 0 && accommodationBooking.getExtraPay() == 0) { //kalo cancel dari waiting payment tapi ada extra pay
            property.setIncome(propertyIncome);
        }

        else if (accommodationBooking.getStatus() == 0 && accommodationBooking.getExtraPay() > 0) {
            property.setIncome(propertyIncome + accommodationBooking.getExtraPay() - accommodationBooking.getTotalPrice());
        }

        else if (accommodationBooking.getStatus() == 2) {
            property.setIncome(propertyIncome);
        }

        else {
            property.setIncome(propertyIncome + accommodationBooking.getExtraPay() - (accommodationBooking.getTotalPrice() + accommodationBooking.getRefund())); //kalo cancel dari waiting payment, refund, atau paid
        }

        accommodationBooking.setStatus(2);
        accommodationBooking.setExtraPay(0);
        accommodationBooking.setRefund(0);
        accommodationBooking.setUpdatedAt(LocalDateTime.now());

        accommodationBookingRepository.save(accommodationBooking);
        propertyRepository.save(property);
        return convertToDetailDto(accommodationBooking);
    }

    // @Override
    // public AccommodationBookingDetailResponseDTO refundAccommodationBooking(PaymentStatusAccommodationBookingDTO dto) {
    //     AccommodationBooking accommodationBooking = accommodationBookingRepository.findByBookingId(dto.getBookingAccommmodationId()).get();

    //     if (accommodationBooking == null) {
    //         throw new RuntimeException("Accommodation Booking with ID " + dto.getBookingAccommmodationId() + " not found");
    //     }

    //     if (accommodationBooking.getStatus() != 3) {
    //         throw new RuntimeException("Accommodation Booking with ID " + dto.getBookingAccommmodationId() + " cannot be refunded because its status is not request refund");
    //     }

    //     LocalDateTime now = LocalDateTime.now();
    //     LocalDateTime checkInDate = accommodationBooking.getCheckInDate();
    //     if (now.equals(checkInDate) || now.isAfter(checkInDate)) { //kalo udah checkInDate
    //         accommodationBooking.setStatus(4);
    //     } 

    //     else {
    //         accommodationBooking.setStatus(1); //kalo belom checkInDate
    //     }

    //     accommodationBooking.setUpdatedAt(LocalDateTime.now());

    //     Property property = getPropertyFromRoom(accommodationBooking.getRoom());
    //     int propertyIncome = property.getIncome();

    //     property.setIncome(propertyIncome - accommodationBooking.getRefund());
    //     accommodationBooking.setRefund(0);
    //     accommodationBookingRepository.save(accommodationBooking);
    //     propertyRepository.save(property);
    //     return convertToDetailDto(accommodationBooking);
    // }

    @Override
    public AccommodationBookingDetailResponseDTO checkPaymentAccommodationBooking(PaymentStatusAccommodationBookingDTO dto) {
        AccommodationBooking accommodationBooking = accommodationBookingRepository.findByBookingId(dto.getBookingAccommmodationId()).get();

        if (accommodationBooking == null) {
            throw new RuntimeException("Accommodation Booking with ID " + dto.getBookingAccommmodationId() + " not found");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime checkInDate = accommodationBooking.getCheckInDate();
        
        switch (accommodationBooking.getStatus()) {
            case 0: //waiting for payment
                if (now.equals(checkInDate) || now.isAfter(checkInDate)) {
                    return cancelAccommodationBooking(dto);
                }
                break;
                
            case 1: //paid
                // if (now.equals(checkInDate) || now.isAfter(checkInDate)) {
                //     accommodationBooking.setStatus(4); // Done
                //     accommodationBooking.setUpdatedAt(LocalDateTime.now());
                //     accommodationBookingRepository.save(accommodationBooking);
                //     return convertToDetailDto(accommodationBooking);
                // }
                break;
                
            case 2: //cancelled
                break;
                
            case 3: //request Refund
                // if (now.equals(checkInDate) || now.isAfter(checkInDate)) {
                //     return refundAccommodationBooking(dto);
                // }
                break;
            case 4: //done
                break;
                
            default:
                throw new RuntimeException("Invalid booking status");
        }
        
        return convertToDetailDto(accommodationBooking);
    }

    @Override
    public List<StatisticResponseDTO> getIncomeStatistic(int month, int year) {
        List<Property> properties = propertyRepository.findAll();
        List <AccommodationBooking> accommodationBookings = accommodationBookingRepository.findAll();
        List<StatisticResponseDTO> statistics = new ArrayList<>();

        for (Property property : properties) {
            int totalIncome = 0;
            for (AccommodationBooking booking : accommodationBookings) {
                if (booking.getRoom().getRoomType().getProperty().equals(property) &&
                        booking.getCheckOutDate().getMonthValue() == month &&
                        booking.getCheckOutDate().getYear() == year && booking.getStatus() == 1 && booking.getCheckOutDate().isBefore(LocalDateTime.now())) {
                    totalIncome += booking.getTotalPrice();
                }
            }

            statistics.add(StatisticResponseDTO.builder()
                    .propertyName(property.getPropertyName())
                    .income(totalIncome)
                    .build());
        }

        return statistics;
    }
}
