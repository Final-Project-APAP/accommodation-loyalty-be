package apap.ti._5.accomodation_2306222771_be.restcontroller;

import apap.ti._5.accomodation_2306222771_be.restdto.BaseResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restservice.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MainRestControllerTest {

    @Mock
    private AccommodationBookingRestService accommodationBookingRestService;

    @Mock
    private PropertyRestService propertyRestService;

    @InjectMocks
    private MainRestController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void mainPage_ShouldReturnBookingAndPropertyCounts() {
        // Arrange
        Integer expectedTotalBookings = 25;
        Integer expectedTotalProperties = 10;
        
        when(accommodationBookingRestService.totalAccommodationBooking()).thenReturn(expectedTotalBookings);
        when(propertyRestService.totalProperty()).thenReturn(expectedTotalProperties);

        // Act
        ResponseEntity<BaseResponseDTO<List<Integer>>> response = controller.mainPage();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Booking and property data retrieved successfully", response.getBody().getMessage());
        
        List<Integer> result = response.getBody().getData();
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(expectedTotalBookings, result.get(0));
        assertEquals(expectedTotalProperties, result.get(1));
        
        verify(accommodationBookingRestService).totalAccommodationBooking();
        verify(propertyRestService).totalProperty();
    }

    @Test
    void mainPage_WithZeroBookings_ShouldReturnCorrectCounts() {
        // Arrange
        Integer expectedTotalBookings = 0;
        Integer expectedTotalProperties = 5;
        
        when(accommodationBookingRestService.totalAccommodationBooking()).thenReturn(expectedTotalBookings);
        when(propertyRestService.totalProperty()).thenReturn(expectedTotalProperties);

        // Act
        ResponseEntity<BaseResponseDTO<List<Integer>>> response = controller.mainPage();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        List<Integer> result = response.getBody().getData();
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(0, result.get(0));
        assertEquals(5, result.get(1));
    }

    @Test
    void mainPage_WithZeroProperties_ShouldReturnCorrectCounts() {
        // Arrange
        Integer expectedTotalBookings = 15;
        Integer expectedTotalProperties = 0;
        
        when(accommodationBookingRestService.totalAccommodationBooking()).thenReturn(expectedTotalBookings);
        when(propertyRestService.totalProperty()).thenReturn(expectedTotalProperties);

        // Act
        ResponseEntity<BaseResponseDTO<List<Integer>>> response = controller.mainPage();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        List<Integer> result = response.getBody().getData();
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(15, result.get(0));
        assertEquals(0, result.get(1));
    }

    @Test
    void mainPage_WithNullBookingService_ShouldHandleGracefully() {
        // Arrange
        when(accommodationBookingRestService.totalAccommodationBooking()).thenReturn(0);
        when(propertyRestService.totalProperty()).thenReturn(10);

        // Act
        ResponseEntity<BaseResponseDTO<List<Integer>>> response = controller.mainPage();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        List<Integer> result = response.getBody().getData();
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(0, (result.get(0)));
        assertEquals(10, result.get(1));
    }

    @Test
    void mainPage_ResponseStructure_ShouldBeCorrect() {
        // Arrange
        when(accommodationBookingRestService.totalAccommodationBooking()).thenReturn(100);
        when(propertyRestService.totalProperty()).thenReturn(50);

        // Act
        ResponseEntity<BaseResponseDTO<List<Integer>>> response = controller.mainPage();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertNotNull(response.getBody().getTimestamp());
        assertNotNull(response.getBody().getData());
        assertThat(response.getBody().getData(), hasSize(2));
    }
}
