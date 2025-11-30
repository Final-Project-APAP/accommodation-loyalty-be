package apap.ti._5.accomodation_2306222771_be.restcontroller;

import apap.ti._5.accomodation_2306222771_be.restdto.request.coupon.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.loyaltypoints.AddLoyaltyPointsRequestDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.response.coupon.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.loyaltypoints.LoyaltyPointsResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restservice.LoyaltyRestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("LoyaltyRestController Unit Tests")
class LoyaltyRestControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private LoyaltyRestService loyaltyRestService;

    @InjectMocks
    private LoyaltyRestController loyaltyRestController;

    private UUID customerId;
    private UUID couponId;
    private CouponResponseDTO sampleCoupon;
    private PurchasedCouponResponseDTO samplePurchasedCoupon;
    private LoyaltyPointsResponseDTO sampleLoyaltyPoints;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(loyaltyRestController).build();
        objectMapper = new ObjectMapper();

        customerId = UUID.randomUUID();
        couponId = UUID.randomUUID();

        sampleCoupon = CouponResponseDTO.builder()
                .couponId(couponId)
                .couponName("Summer Discount")
                .description("Get 20% off on summer bookings")
                .points(100)
                .percentOff(20)
                .build();

        samplePurchasedCoupon = PurchasedCouponResponseDTO.builder()
                .couponId(couponId)
                .couponName("Summer Discount")
                .description("Get 20% off on summer bookings")
                .points(100)
                .percentOff(20)
                .code("SUMM" + customerId.toString().substring(0, 4).toUpperCase() + "0001")
                .purchasedDate("2025-11-30T10:00:00")
                .usedDate(null)
                .build();

        sampleLoyaltyPoints = LoyaltyPointsResponseDTO.builder()
                .customerId(customerId)
                .points(500)
                .build();
    }

    // ✅ GET ALL COUPONS - SUCCESS
    @Test
    @DisplayName("✅ Get All Coupons - Success")
    void testGetAllCoupons_Success() throws Exception {
        List<CouponResponseDTO> coupons = Arrays.asList(sampleCoupon);
        when(loyaltyRestService.getAllCoupons()).thenReturn(coupons);

        mockMvc.perform(get("/api/loyalty/coupons")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].couponId").value(couponId.toString()))
                .andExpect(jsonPath("$.data[0].percentOff").value(20));

        verify(loyaltyRestService, times(1)).getAllCoupons();
    }

    // ✅ GET ALL PURCHASED COUPONS - SUCCESS
    @Test
    @DisplayName("✅ Get All Purchased Coupons - Success")
    void testGetAllPurchasedCoupons_Success() throws Exception {
        List<PurchasedCouponResponseDTO> purchasedCoupons = Arrays.asList(samplePurchasedCoupon);
        when(loyaltyRestService.getAllPurchasedCoupons(customerId)).thenReturn(purchasedCoupons);

        mockMvc.perform(get("/api/loyalty/purchased-coupons/{customerId}", customerId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].code").exists())
                .andExpect(jsonPath("$.data[0].purchasedDate").exists());

        verify(loyaltyRestService, times(1)).getAllPurchasedCoupons(customerId);
    }

    // ❌ GET ALL PURCHASED COUPONS - ACCESS DENIED
    @Test
    @DisplayName("❌ Get All Purchased Coupons - Access Denied")
    void testGetAllPurchasedCoupons_AccessDenied() throws Exception {
        when(loyaltyRestService.getAllPurchasedCoupons(customerId))
                .thenThrow(new RuntimeException("Access denied"));

        mockMvc.perform(get("/api/loyalty/purchased-coupons/{customerId}", customerId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Access denied"));

        verify(loyaltyRestService, times(1)).getAllPurchasedCoupons(customerId);
    }

    // ✅ GET LOYALTY POINTS - SUCCESS
    @Test
    @DisplayName("✅ Get Loyalty Points - Success")
    void testGetLoyaltyPoints_Success() throws Exception {
        when(loyaltyRestService.getLoyaltyPoints(customerId)).thenReturn(sampleLoyaltyPoints);

        mockMvc.perform(get("/api/loyalty/points/{customerId}", customerId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.points").value(500));

        verify(loyaltyRestService, times(1)).getLoyaltyPoints(customerId);
    }

    // ✅ CREATE COUPON - SUCCESS
    @Test
    @DisplayName("✅ Create Coupon - Success")
    void testCreateCoupon_Success() throws Exception {
        CreateCouponRequestDTO createRequest = CreateCouponRequestDTO.builder()
                .couponName("New Coupon")
                .description("New coupon description")
                .points(100)
                .percentOff(15)
                .build();

        when(loyaltyRestService.createCoupon(any(CreateCouponRequestDTO.class)))
                .thenReturn(sampleCoupon);

        String requestBody = objectMapper.writeValueAsString(createRequest);

        mockMvc.perform(post("/api/loyalty/coupons/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.couponId").value(couponId.toString()));

        verify(loyaltyRestService, times(1)).createCoupon(any(CreateCouponRequestDTO.class));
    }

    // ❌ CREATE COUPON - INVALID (Missing Coupon Name)
    @Test
    @DisplayName("❌ Create Coupon - Missing Coupon Name")
    void testCreateCoupon_MissingCouponName() throws Exception {
        CreateCouponRequestDTO invalidRequest = CreateCouponRequestDTO.builder()
                .description("New coupon description")
                .points(100)
                .percentOff(15)
                .build();

        String requestBody = objectMapper.writeValueAsString(invalidRequest);

        mockMvc.perform(post("/api/loyalty/coupons/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());

        verify(loyaltyRestService, never()).createCoupon(any());
    }

    // ❌ CREATE COUPON - INVALID (Invalid Points)
    @Test
    @DisplayName("❌ Create Coupon - Invalid Points (Less Than 1)")
    void testCreateCoupon_InvalidPoints() throws Exception {
        CreateCouponRequestDTO invalidRequest = CreateCouponRequestDTO.builder()
                .couponName("New Coupon")
                .description("New coupon description")
                .points(0) // Invalid
                .percentOff(15)
                .build();

        String requestBody = objectMapper.writeValueAsString(invalidRequest);

        mockMvc.perform(post("/api/loyalty/coupons/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());

        verify(loyaltyRestService, never()).createCoupon(any());
    }

    // ✅ UPDATE COUPON - SUCCESS
    @Test
    @DisplayName("✅ Update Coupon - Success")
    void testUpdateCoupon_Success() throws Exception {
        UpdateCouponRequestDTO updateRequest = UpdateCouponRequestDTO.builder()
                .couponId(couponId)
                .couponName("Updated Coupon")
                .description("Updated description")
                .points(150)
                .percentOff(25)
                .build();

        when(loyaltyRestService.updateCoupon(any(UpdateCouponRequestDTO.class)))
                .thenReturn(sampleCoupon);

        String requestBody = objectMapper.writeValueAsString(updateRequest);

        mockMvc.perform(put("/api/loyalty/coupons/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.couponId").value(couponId.toString()));

        verify(loyaltyRestService, times(1)).updateCoupon(any(UpdateCouponRequestDTO.class));
    }

    // ❌ UPDATE COUPON - COUPON NOT FOUND
    @Test
    @DisplayName("❌ Update Coupon - Coupon Not Found")
    void testUpdateCoupon_NotFound() throws Exception {
        UpdateCouponRequestDTO updateRequest = UpdateCouponRequestDTO.builder()
                .couponId(couponId)
                .couponName("Updated Coupon")
                .description("Updated description")
                .points(150)
                .percentOff(25)
                .build();

        when(loyaltyRestService.updateCoupon(any(UpdateCouponRequestDTO.class)))
                .thenThrow(new RuntimeException("Coupon not found"));

        String requestBody = objectMapper.writeValueAsString(updateRequest);

        mockMvc.perform(put("/api/loyalty/coupons/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(loyaltyRestService, times(1)).updateCoupon(any(UpdateCouponRequestDTO.class));
    }

    // ✅ GET COUPON DETAIL - SUCCESS
    @Test
    @DisplayName("✅ Get Coupon Detail - Success")
    void testGetCouponDetail_Success() throws Exception {
        when(loyaltyRestService.couponDetail(couponId)).thenReturn(sampleCoupon);

        mockMvc.perform(get("/api/loyalty/coupons/{couponId}", couponId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.couponId").value(couponId.toString()));

        verify(loyaltyRestService, times(1)).couponDetail(couponId);
    }

    // ❌ GET COUPON DETAIL - NOT FOUND
    @Test
    @DisplayName("❌ Get Coupon Detail - Coupon Not Found")
    void testGetCouponDetail_NotFound() throws Exception {
        when(loyaltyRestService.couponDetail(couponId))
                .thenThrow(new RuntimeException("Coupon not found"));

        mockMvc.perform(get("/api/loyalty/coupons/{couponId}", couponId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(loyaltyRestService, times(1)).couponDetail(couponId);
    }

    // ✅ PURCHASE COUPON - SUCCESS
    @Test
    @DisplayName("✅ Purchase Coupon - Success")
    void testPurchaseCoupon_Success() throws Exception {
        PurchaseCouponRequestDTO purchaseRequest = PurchaseCouponRequestDTO.builder()
                .customerId(customerId)
                .couponId(couponId)
                .build();

        when(loyaltyRestService.purchaseCoupon(any(PurchaseCouponRequestDTO.class)))
                .thenReturn(sampleCoupon);

        String requestBody = objectMapper.writeValueAsString(purchaseRequest);

        mockMvc.perform(post("/api/loyalty/coupons/purchase")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201));

        verify(loyaltyRestService, times(1)).purchaseCoupon(any(PurchaseCouponRequestDTO.class));
    }

    // ❌ PURCHASE COUPON - INSUFFICIENT POINTS
    @Test
    @DisplayName("❌ Purchase Coupon - Insufficient Points")
    void testPurchaseCoupon_InsufficientPoints() throws Exception {
        PurchaseCouponRequestDTO purchaseRequest = PurchaseCouponRequestDTO.builder()
                .customerId(customerId)
                .couponId(couponId)
                .build();

        when(loyaltyRestService.purchaseCoupon(any(PurchaseCouponRequestDTO.class)))
                .thenThrow(new RuntimeException("Insufficient loyalty points"));

        String requestBody = objectMapper.writeValueAsString(purchaseRequest);

        mockMvc.perform(post("/api/loyalty/coupons/purchase")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Insufficient loyalty points"));

        verify(loyaltyRestService, times(1)).purchaseCoupon(any(PurchaseCouponRequestDTO.class));
    }

    // ✅ ADD LOYALTY POINTS - SUCCESS
    @Test
    @DisplayName("✅ Add Loyalty Points - Success")
    void testAddLoyaltyPoints_Success() throws Exception {
        AddLoyaltyPointsRequestDTO addRequest = AddLoyaltyPointsRequestDTO.builder()
                .customerId(customerId)
                .points(100)
                .build();

        when(loyaltyRestService.addLoyaltyPoints(any(AddLoyaltyPointsRequestDTO.class)))
                .thenReturn(sampleLoyaltyPoints);

        String requestBody = objectMapper.writeValueAsString(addRequest);

        mockMvc.perform(post("/api/loyalty/points/add")
                .contentType(MediaType.APPLICATION_JSON)
                .header("x-api-key", "test-api-key")
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.points").value(500));

        verify(loyaltyRestService, times(1)).addLoyaltyPoints(any(AddLoyaltyPointsRequestDTO.class));
    }

    // ❌ ADD LOYALTY POINTS - INVALID (Zero Points)
    @Test
    @DisplayName("❌ Add Loyalty Points - Invalid Points")
    void testAddLoyaltyPoints_InvalidPoints() throws Exception {
        AddLoyaltyPointsRequestDTO invalidRequest = AddLoyaltyPointsRequestDTO.builder()
                .customerId(customerId)
                .points(0) // Invalid
                .build();

        String requestBody = objectMapper.writeValueAsString(invalidRequest);

        mockMvc.perform(post("/api/loyalty/points/add")
                .contentType(MediaType.APPLICATION_JSON)
                .header("x-api-key", "test-api-key")
                .content(requestBody))
                .andExpect(status().isBadRequest());

        verify(loyaltyRestService, never()).addLoyaltyPoints(any());
    }

    // ✅ USE COUPON - SUCCESS
    @Test
    @DisplayName("✅ Use Coupon - Success")
    void testUseCoupon_Success() throws Exception {
        UseCouponRequestDTO useRequest = UseCouponRequestDTO.builder()
                .code("SUMM" + customerId.toString().substring(0, 4).toUpperCase() + "0001")
                .customerId(customerId)
                .build();

        UseCouponResponseDTO response = UseCouponResponseDTO.builder()
                .percentOff(20)
                .build();

        when(loyaltyRestService.useCoupon(any(UseCouponRequestDTO.class)))
                .thenReturn(response);

        String requestBody = objectMapper.writeValueAsString(useRequest);

        mockMvc.perform(post("/api/loyalty/purchased-coupons/use")
                .contentType(MediaType.APPLICATION_JSON)
                .header("x-api-key", "test-api-key")
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.percentOff").value(20));

        verify(loyaltyRestService, times(1)).useCoupon(any(UseCouponRequestDTO.class));
    }

    // ❌ USE COUPON - INVALID CODE
    @Test
    @DisplayName("❌ Use Coupon - Invalid Code")
    void testUseCoupon_InvalidCode() throws Exception {
        UseCouponRequestDTO useRequest = UseCouponRequestDTO.builder()
                .code("INVALID")
                .customerId(customerId)
                .build();

        when(loyaltyRestService.useCoupon(any(UseCouponRequestDTO.class)))
                .thenThrow(new RuntimeException("Invalid coupon code"));

        String requestBody = objectMapper.writeValueAsString(useRequest);

        mockMvc.perform(post("/api/loyalty/purchased-coupons/use")
                .contentType(MediaType.APPLICATION_JSON)
                .header("x-api-key", "test-api-key")
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid coupon code"));

        verify(loyaltyRestService, times(1)).useCoupon(any(UseCouponRequestDTO.class));
    }
}
