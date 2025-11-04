package apap.ti._5.accomodation_2306222771_be.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import apap.ti._5.accomodation_2306222771_be.restservice.AccommodationBookingRestService;
import apap.ti._5.accomodation_2306222771_be.restdto.request.accommodationbooking.PaymentStatusAccommodationBookingDTO;
import apap.ti._5.accomodation_2306222771_be.repository.AccommodationBookingRepository;

@Component
public class BookingScheduler {

    private final AccommodationBookingRestService accommodationBookingRestService;
    private final AccommodationBookingRepository accommodationBookingRepository;

    public BookingScheduler(AccommodationBookingRestService accommodationBookingRestService, 
                           AccommodationBookingRepository accommodationBookingRepository) {
        this.accommodationBookingRestService = accommodationBookingRestService;
        this.accommodationBookingRepository = accommodationBookingRepository;
    }

    // Jalankan setiap 30 menit untuk check semua booking
    // @Scheduled(cron = "0 0 14 * * *")
    @Scheduled(fixedRate = 1000 * 60)
    public void processAllBookingStatusUpdates() {
        // Ambil semua booking yang belum final (status 0, 1, 3)
        var activeBookings = accommodationBookingRepository.findAll()
                .stream()
                .filter(booking -> booking.getStatus() == 0 || booking.getStatus() == 1 || booking.getStatus() == 3)
                .toList();
        
        int processedCount = 0;
        
        for (var booking : activeBookings) {
            try {
                PaymentStatusAccommodationBookingDTO dto = PaymentStatusAccommodationBookingDTO.builder()
                        .bookingAccommmodationId(booking.getBookingId())
                        .build();
                
                accommodationBookingRestService.checkPaymentAccommodationBooking(dto);
                processedCount++;
            } catch (Exception e) {
                System.err.println("Error processing booking " + booking.getBookingId() + ": " + e.getMessage());
            }
        }
        
        if (processedCount > 0) {
            System.out.println("Auto-processed " + processedCount + " bookings");
        }
    }

    // Atau jalankan setiap hari jam 14:00 (check-in time)
    @Scheduled(cron = "0 0 14 * * *")
    public void processCheckInTime() {
        processAllBookingStatusUpdates();
    }
}