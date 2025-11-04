package apap.ti._5.accomodation_2306222771_be.restdto.response.accomodationbooking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccommodationBookingDetailResponseDTO {
    private String bookingId;
    private String propertyName;
    private UUID customerId;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private boolean isBreakfast;
    private LocalDateTime checkInDate;
    private LocalDateTime checkOutDate;
    private int totalDays;
    private int totalPrice;
    private int bookingStatus;
    private int refund;
    private int capacity;
    private String roomName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private int extraPay;
}

