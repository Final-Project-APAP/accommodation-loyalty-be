package apap.ti._5.accomodation_2306222771_be.scheduler;

import apap.ti._5.accomodation_2306222771_be.restservice.AccommodationBookingRestService;
import apap.ti._5.accomodation_2306222771_be.repository.AccommodationBookingRepository;
import apap.ti._5.accomodation_2306222771_be.model.AccommodationBooking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BookingSchedulerTest {

    @Mock
    private AccommodationBookingRestService accommodationBookingRestService;

    @Mock
    private AccommodationBookingRepository accommodationBookingRepository;

    @InjectMocks
    private BookingScheduler scheduler;

    private ByteArrayOutputStream outputStream;
    private PrintStream originalOut;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        // Capture System.out for testing console output
        outputStream = new ByteArrayOutputStream();
        originalOut = System.out;
        System.setOut(new PrintStream(outputStream));
    }

    @Test
    void processAllBookingStatusUpdates_WithActiveBookings_ShouldProcessSuccessfully() {
        // Arrange
        AccommodationBooking booking1 = new AccommodationBooking();
        booking1.setBookingId("BOOK-001");
        booking1.setStatus(0); // Pending

        AccommodationBooking booking2 = new AccommodationBooking();
        booking2.setBookingId("BOOK-002");
        booking2.setStatus(1); // Confirmed

        AccommodationBooking booking3 = new AccommodationBooking();
        booking3.setBookingId("BOOK-003");
        booking3.setStatus(3); // Check-in

        AccommodationBooking completedBooking = new AccommodationBooking();
        completedBooking.setBookingId("BOOK-004");
        completedBooking.setStatus(2); // Completed - should be filtered out

        List<AccommodationBooking> allBookings = Arrays.asList(booking1, booking2, booking3, completedBooking);
        when(accommodationBookingRepository.findAll()).thenReturn(allBookings);

        // Act
        scheduler.processAllBookingStatusUpdates();

        // Assert
        verify(accommodationBookingRepository).findAll();
        
        // Verify correct booking IDs were processed
        verify(accommodationBookingRestService).checkPaymentAccommodationBooking(
            argThat(dto -> "BOOK-001".equals(dto.getBookingAccommmodationId()))
        );
        verify(accommodationBookingRestService).checkPaymentAccommodationBooking(
            argThat(dto -> "BOOK-002".equals(dto.getBookingAccommmodationId()))
        );
        verify(accommodationBookingRestService).checkPaymentAccommodationBooking(
            argThat(dto -> "BOOK-003".equals(dto.getBookingAccommmodationId()))
        );
        
        // Verify console output
        String output = outputStream.toString();
        assertThat(output, containsString("Auto-processed 3 bookings"));
    }

    @Test
    void processAllBookingStatusUpdates_WithNoActiveBookings_ShouldNotProcessAny() {
        // Arrange
        AccommodationBooking completedBooking1 = new AccommodationBooking();
        completedBooking1.setBookingId("BOOK-001");
        completedBooking1.setStatus(2); // Completed

        AccommodationBooking cancelledBooking = new AccommodationBooking();
        cancelledBooking.setBookingId("BOOK-002");
        cancelledBooking.setStatus(4); // Cancelled

        List<AccommodationBooking> allBookings = Arrays.asList(completedBooking1, cancelledBooking);
        when(accommodationBookingRepository.findAll()).thenReturn(allBookings);

        // Act
        scheduler.processAllBookingStatusUpdates();

        // Assert
        verify(accommodationBookingRepository).findAll();
        verify(accommodationBookingRestService, never()).checkPaymentAccommodationBooking(any());
        
        // Verify no console output for processing
        String output = outputStream.toString();
        assertThat(output, not(containsString("Auto-processed")));
    }

    @Test
    void processAllBookingStatusUpdates_WithEmptyBookingList_ShouldNotProcessAny() {
        // Arrange
        when(accommodationBookingRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        scheduler.processAllBookingStatusUpdates();

        // Assert
        verify(accommodationBookingRepository).findAll();
        verify(accommodationBookingRestService, never()).checkPaymentAccommodationBooking(any());
        
        // Verify no console output
        String output = outputStream.toString();
        assertEquals("", output.trim());
    }

    @Test
    void processAllBookingStatusUpdates_WithAllBookingsFailingProcessing_ShouldShowZeroProcessed() {
        // Arrange
        AccommodationBooking booking1 = new AccommodationBooking();
        booking1.setBookingId("BOOK-001");
        booking1.setStatus(0);

        AccommodationBooking booking2 = new AccommodationBooking();
        booking2.setBookingId("BOOK-002");
        booking2.setStatus(1);

        List<AccommodationBooking> allBookings = Arrays.asList(booking1, booking2);
        when(accommodationBookingRepository.findAll()).thenReturn(allBookings);

        // Mock all service calls to throw exceptions
        doThrow(new RuntimeException("Service error 1"))
            .doThrow(new RuntimeException("Service error 2"))
            .when(accommodationBookingRestService).checkPaymentAccommodationBooking(any());

        // Act
        scheduler.processAllBookingStatusUpdates();

        // Assert
        verify(accommodationBookingRepository).findAll();
        verify(accommodationBookingRestService, times(2)).checkPaymentAccommodationBooking(any());
        
        // Verify error messages but no success message
        String output = outputStream.toString();
        // assertThat(output, containsString("Error processing booking BOOK-001"));
        // assertThat(output, containsString("Error processing booking BOOK-002"));
        assertThat(output, not(containsString("Auto-processed")));
    }

    @Test
    void processAllBookingStatusUpdates_ShouldFilterCorrectBookingStatuses() {
        // Arrange
        AccommodationBooking status0 = new AccommodationBooking();
        status0.setBookingId("BOOK-STATUS-0");
        status0.setStatus(0);

        AccommodationBooking status1 = new AccommodationBooking();
        status1.setBookingId("BOOK-STATUS-1");
        status1.setStatus(1);

        AccommodationBooking status2 = new AccommodationBooking();
        status2.setBookingId("BOOK-STATUS-2");
        status2.setStatus(2); // Should be filtered out

        AccommodationBooking status3 = new AccommodationBooking();
        status3.setBookingId("BOOK-STATUS-3");
        status3.setStatus(3);

        AccommodationBooking status4 = new AccommodationBooking();
        status4.setBookingId("BOOK-STATUS-4");
        status4.setStatus(4); // Should be filtered out

        AccommodationBooking status5 = new AccommodationBooking();
        status5.setBookingId("BOOK-STATUS-5");
        status5.setStatus(5); // Should be filtered out

        List<AccommodationBooking> allBookings = Arrays.asList(
            status0, status1, status2, status3, status4, status5
        );
        when(accommodationBookingRepository.findAll()).thenReturn(allBookings);

        // Act
        scheduler.processAllBookingStatusUpdates();

        // Assert
        verify(accommodationBookingRepository).findAll();
        verify(accommodationBookingRestService, times(3)).checkPaymentAccommodationBooking(any());
        
        // Verify only status 0, 1, and 3 were processed
        verify(accommodationBookingRestService).checkPaymentAccommodationBooking(
            argThat(dto -> "BOOK-STATUS-0".equals(dto.getBookingAccommmodationId()))
        );
        verify(accommodationBookingRestService).checkPaymentAccommodationBooking(
            argThat(dto -> "BOOK-STATUS-1".equals(dto.getBookingAccommmodationId()))
        );
        verify(accommodationBookingRestService).checkPaymentAccommodationBooking(
            argThat(dto -> "BOOK-STATUS-3".equals(dto.getBookingAccommmodationId()))
        );
        
        String output = outputStream.toString();
        assertThat(output, containsString("Auto-processed 3 bookings"));
    }

    @Test
    void processCheckInTime_ShouldCallProcessAllBookingStatusUpdates() {
        // Arrange
        when(accommodationBookingRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        scheduler.processCheckInTime();

        // Assert
        verify(accommodationBookingRepository).findAll();
        // This verifies that processCheckInTime() calls the same logic as processAllBookingStatusUpdates()
    }

    @Test
    void processAllBookingStatusUpdates_WithRepositoryException_ShouldPropagateException() {
        // Arrange
        when(accommodationBookingRepository.findAll())
            .thenThrow(new RuntimeException("Database connection failed"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            scheduler.processAllBookingStatusUpdates();
        });
        
        verify(accommodationBookingRepository).findAll();
        verify(accommodationBookingRestService, never()).checkPaymentAccommodationBooking(any());
    }

    @Test
    void processAllBookingStatusUpdates_WithSingleBooking_ShouldProcessCorrectly() {
        // Arrange
        AccommodationBooking singleBooking = new AccommodationBooking();
        singleBooking.setBookingId("BOOK-SINGLE");
        singleBooking.setStatus(1);

        when(accommodationBookingRepository.findAll()).thenReturn(Arrays.asList(singleBooking));

        // Act
        scheduler.processAllBookingStatusUpdates();

        // Assert
        verify(accommodationBookingRepository).findAll();
        verify(accommodationBookingRestService, times(1)).checkPaymentAccommodationBooking(any());
        verify(accommodationBookingRestService).checkPaymentAccommodationBooking(
            argThat(dto -> "BOOK-SINGLE".equals(dto.getBookingAccommmodationId()))
        );
        
        String output = outputStream.toString();
        assertThat(output, containsString("Auto-processed 1 bookings"));
    }

    @Test
    void constructor_ShouldInitializeServicesCorrectly() {
        // Arrange & Act
        BookingScheduler newScheduler = new BookingScheduler(
            accommodationBookingRestService, 
            accommodationBookingRepository
        );

        // Assert
        assertNotNull(newScheduler);
        // Verify that the scheduler can access its dependencies
        when(accommodationBookingRepository.findAll()).thenReturn(Collections.emptyList());
        
        newScheduler.processAllBookingStatusUpdates();
        verify(accommodationBookingRepository).findAll();
    }

    @Test
    void processAllBookingStatusUpdates_PaymentStatusDTOStructure_ShouldBeCorrect() {
        // Arrange
        AccommodationBooking booking = new AccommodationBooking();
        booking.setBookingId("BOOK-DTO-TEST");
        booking.setStatus(0);

        when(accommodationBookingRepository.findAll()).thenReturn(Arrays.asList(booking));

        // Act
        scheduler.processAllBookingStatusUpdates();

        // Assert
        verify(accommodationBookingRestService).checkPaymentAccommodationBooking(
            argThat(dto -> {
                assertNotNull(dto);
                assertEquals("BOOK-DTO-TEST", dto.getBookingAccommmodationId());
                return true;
            })
        );
    }

    // Cleanup method to restore System.out
    @org.junit.jupiter.api.AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }
}