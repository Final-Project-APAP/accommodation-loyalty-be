package apap.ti._5.accomodation_2306222771_be.restdto.request.accommodationbooking;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateAccommodationBookingRequestDTO {
    @NotBlank(message = "Booking ID is required")
    private String bookingId;

    @NotBlank(message = "Property ID is required")
    private String propertyId;

    @NotBlank(message = "Room type ID is required")
    private String roomTypeId;

    @NotBlank(message = "Room ID is required")
    private String roomId;

    @NotBlank(message = "Room name is required")
    @Size(max = 100, message = "Room name must not exceed 100 characters")
    private String roomName;

    @NotNull(message = "Check in date is required")
    private LocalDate checkIn;

    @NotNull(message = "Check out date is required")
    private LocalDate checkOut;

    @NotNull(message = "Customer ID is required")
    private UUID customerId;

    @NotNull(message = "Customer name is required")
    @Size(max = 100, message = "Customer name must not exceed 100 characters")
    private String customerName;

    @NotNull(message = "Customer email is required")
    @Email(message = "Customer email must be a valid email address")
    private String customerEmail;

    @NotNull(message = "Customer phone number is required")
    @Size(min = 10, max = 15, message = "Customer phone number must be between 10 and 15 digits")
    private String customerPhone;

    @NotNull(message = "Breakfast option is required")
    private Boolean breakfast;

    @NotNull(message = "Capacity is required")
    private Integer capacity;
}
