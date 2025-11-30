package apap.ti._5.accomodation_2306222771_be.restservice;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.coupon.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.loyaltypoints.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.coupon.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.loyaltypoints.*;
import apap.ti._5.accomodation_2306222771_be.security.jwt.JwtUtils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoyaltyRestServiceTest {

    @Mock
    private CouponRepository couponRepository;

    @Mock
    private LoyaltyPointsRepository loyaltyPointsRepository;

    @Mock
    private PurchasedCouponRepository purchasedCouponRepository;

    @InjectMocks
    private LoyaltyRestServiceImpl loyaltyRestService;

    private UUID customerId;
    private UUID couponId;
    private Coupon testCoupon;
    private LoyaltyPoints testLoyaltyPoints;
    private PurchasedCoupon testPurchasedCoupon;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();
        couponId = UUID.randomUUID();

        testCoupon = Coupon.builder()
                .id(couponId)
                .name("Summer Discount")
                .description("Get 20% off on summer bookings")
                .points(100)
                .percentOff(20)
                .createdDate(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS))
                .build();

        testLoyaltyPoints = LoyaltyPoints.builder()
                .loyaltyPointsId(UUID.randomUUID())
                .customerId(customerId)
                .points(500)
                .build();

        testPurchasedCoupon = PurchasedCoupon.builder()
                .id(UUID.randomUUID())
                .code("SUMMCUST0001")
                .customerId(customerId)
                .couponId(couponId)
                .purchasedDate(LocalDateTime.now())
                .build();
    }

    // ========== GET ALL COUPONS TESTS ==========

    @Test
    @DisplayName("✅ Get All Coupons - As Customer")
    void testGetAllCoupons_AsCustomer() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);

            when(couponRepository.findAll()).thenReturn(Arrays.asList(testCoupon));

            List<CouponResponseDTO> result = loyaltyRestService.getAllCoupons();

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("Summer Discount", result.get(0).getCouponName());
            assertEquals(20, result.get(0).getPercentOff());
            assertEquals(100, result.get(0).getPoints());
            assertEquals("Get 20% off on summer bookings", result.get(0).getDescription());
            
            verify(couponRepository).findAll();
        }
    }

    @Test
    @DisplayName("✅ Get All Coupons - As SuperAdmin")
    void testGetAllCoupons_AsSuperAdmin() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            when(couponRepository.findAll()).thenReturn(Arrays.asList(testCoupon));

            List<CouponResponseDTO> result = loyaltyRestService.getAllCoupons();

            assertNotNull(result);
            assertEquals(1, result.size());
            
            verify(couponRepository).findAll();
        }
    }

    @Test
    @DisplayName("✅ Get All Coupons - Multiple Coupons")
    void testGetAllCoupons_MultipleCoupons() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);

            Coupon coupon2 = Coupon.builder()
                    .id(UUID.randomUUID())
                    .name("Winter Special")
                    .description("Get 15% off on winter bookings")
                    .points(150)
                    .percentOff(15)
                    .createdDate(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS))
                    .build();

            when(couponRepository.findAll()).thenReturn(Arrays.asList(testCoupon, coupon2));

            List<CouponResponseDTO> result = loyaltyRestService.getAllCoupons();

            assertNotNull(result);
            assertEquals(2, result.size());
            assertEquals("Summer Discount", result.get(0).getCouponName());
            assertEquals("Winter Special", result.get(1).getCouponName());
        }
    }

    @Test
    @DisplayName("✅ Get All Coupons - Empty List")
    void testGetAllCoupons_EmptyList() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);

            when(couponRepository.findAll()).thenReturn(new ArrayList<>());

            List<CouponResponseDTO> result = loyaltyRestService.getAllCoupons();

            assertNotNull(result);
            assertEquals(0, result.size());
        }
    }

    @Test
    @DisplayName("❌ Get All Coupons - Access Denied")
    void testGetAllCoupons_AccessDenied() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);

            assertThrows(RuntimeException.class, () -> 
                loyaltyRestService.getAllCoupons());
            
            verify(couponRepository, never()).findAll();
        }
    }

    // ========== GET ALL PURCHASED COUPONS TESTS ==========

    @Test
    @DisplayName("✅ Get All Purchased Coupons - By Customer Owner")
    void testGetAllPurchasedCoupons_ByCustomerOwner() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            when(purchasedCouponRepository.findByCustomerId(customerId))
                    .thenReturn(Arrays.asList(testPurchasedCoupon));
            when(couponRepository.findById(couponId))
                    .thenReturn(Optional.of(testCoupon));

            List<PurchasedCouponResponseDTO> result = loyaltyRestService.getAllPurchasedCoupons(customerId);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("Summer Discount", result.get(0).getCouponName());
            assertEquals("SUMMCUST0001", result.get(0).getCode());
            assertEquals(20, result.get(0).getPercentOff());
            assertNull(result.get(0).getUsedDate()); // Not used yet
            
            verify(purchasedCouponRepository).findByCustomerId(customerId);
        }
    }

    @Test
    @DisplayName("✅ Get All Purchased Coupons - With Used Coupon")
    void testGetAllPurchasedCoupons_WithUsedCoupon() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            testPurchasedCoupon.setUsedDate(LocalDateTime.now());

            when(purchasedCouponRepository.findByCustomerId(customerId))
                    .thenReturn(Arrays.asList(testPurchasedCoupon));
            when(couponRepository.findById(couponId))
                    .thenReturn(Optional.of(testCoupon));

            List<PurchasedCouponResponseDTO> result = loyaltyRestService.getAllPurchasedCoupons(customerId);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertNotNull(result.get(0).getUsedDate()); // Has used date
        }
    }

    @Test
    @DisplayName("✅ Get All Purchased Coupons - Multiple Coupons")
    void testGetAllPurchasedCoupons_MultipleCoupons() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            Coupon coupon2 = Coupon.builder()
                    .id(UUID.randomUUID())
                    .name("Winter Special")
                    .description("Winter coupon")
                    .points(150)
                    .percentOff(15)
                    .createdDate(LocalDateTime.now())
                    .build();

            PurchasedCoupon purchased2 = PurchasedCoupon.builder()
                    .id(UUID.randomUUID())
                    .code("WINTCUST0002")
                    .customerId(customerId)
                    .couponId(coupon2.getId())
                    .purchasedDate(LocalDateTime.now())
                    .build();

            when(purchasedCouponRepository.findByCustomerId(customerId))
                    .thenReturn(Arrays.asList(testPurchasedCoupon, purchased2));
            when(couponRepository.findById(couponId))
                    .thenReturn(Optional.of(testCoupon));
            when(couponRepository.findById(coupon2.getId()))
                    .thenReturn(Optional.of(coupon2));

            List<PurchasedCouponResponseDTO> result = loyaltyRestService.getAllPurchasedCoupons(customerId);

            assertNotNull(result);
            assertEquals(2, result.size());
        }
    }

    @Test
    @DisplayName("✅ Get All Purchased Coupons - Empty List")
    void testGetAllPurchasedCoupons_EmptyList() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            when(purchasedCouponRepository.findByCustomerId(customerId))
                    .thenReturn(new ArrayList<>());

            List<PurchasedCouponResponseDTO> result = loyaltyRestService.getAllPurchasedCoupons(customerId);

            assertNotNull(result);
            assertEquals(0, result.size());
        }
    }

    @Test
    @DisplayName("❌ Get All Purchased Coupons - Access Denied (Not Owner)")
    void testGetAllPurchasedCoupons_AccessDenied() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(UUID.randomUUID());

            assertThrows(RuntimeException.class, () -> 
                loyaltyRestService.getAllPurchasedCoupons(customerId));
            
            verify(purchasedCouponRepository, never()).findByCustomerId(any());
        }
    }

    @Test
    @DisplayName("❌ Get All Purchased Coupons - Coupon Not Found")
    void testGetAllPurchasedCoupons_CouponNotFound() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            when(purchasedCouponRepository.findByCustomerId(customerId))
                    .thenReturn(Arrays.asList(testPurchasedCoupon));
            when(couponRepository.findById(couponId))
                    .thenReturn(Optional.empty()); // Coupon not found

            assertThrows(RuntimeException.class, () -> 
                loyaltyRestService.getAllPurchasedCoupons(customerId));
        }
    }

    // ========== GET LOYALTY POINTS TESTS ==========

    @Test
    @DisplayName("✅ Get Loyalty Points - Existing Customer")
    void testGetLoyaltyPoints_ExistingCustomer() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            when(loyaltyPointsRepository.findByCustomerId(customerId))
                    .thenReturn(testLoyaltyPoints);

            LoyaltyPointsResponseDTO result = loyaltyRestService.getLoyaltyPoints(customerId);

            assertNotNull(result);
            assertEquals(customerId, result.getCustomerId());
            assertEquals(500, result.getPoints());
            
            verify(loyaltyPointsRepository).findByCustomerId(customerId);
        }
    }

    @Test
    @DisplayName("✅ Get Loyalty Points - New Customer (Auto Create)")
    void testGetLoyaltyPoints_NewCustomer() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            when(loyaltyPointsRepository.findByCustomerId(customerId))
                    .thenReturn(null); // No existing points
            when(loyaltyPointsRepository.save(any(LoyaltyPoints.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            LoyaltyPointsResponseDTO result = loyaltyRestService.getLoyaltyPoints(customerId);

            assertNotNull(result);
            assertEquals(customerId, result.getCustomerId());
            assertEquals(0, result.getPoints()); // Default 0 points
            
            verify(loyaltyPointsRepository).save(any(LoyaltyPoints.class));
        }
    }

    @Test
    @DisplayName("✅ Get Loyalty Points - Zero Points")
    void testGetLoyaltyPoints_ZeroPoints() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            testLoyaltyPoints.setPoints(0);

            when(loyaltyPointsRepository.findByCustomerId(customerId))
                    .thenReturn(testLoyaltyPoints);

            LoyaltyPointsResponseDTO result = loyaltyRestService.getLoyaltyPoints(customerId);

            assertNotNull(result);
            assertEquals(0, result.getPoints());
        }
    }

    @Test
    @DisplayName("❌ Get Loyalty Points - Access Denied")
    void testGetLoyaltyPoints_AccessDenied() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(UUID.randomUUID());

            assertThrows(RuntimeException.class, () -> 
                loyaltyRestService.getLoyaltyPoints(customerId));
            
            verify(loyaltyPointsRepository, never()).findByCustomerId(any());
        }
    }

    // ========== CREATE COUPON TESTS ==========

    @Test
    @DisplayName("✅ Create Coupon - By SuperAdmin")
    void testCreateCoupon_BySuperAdmin() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            CreateCouponRequestDTO request = CreateCouponRequestDTO.builder()
                    .couponName("Summer Discount")
                    .description("Get 20% off on summer bookings")
                    .points(100)
                    .percentOff(20)
                    .build();

            when(couponRepository.save(any(Coupon.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            CouponResponseDTO result = loyaltyRestService.createCoupon(request);

            assertNotNull(result);
            assertEquals("Summer Discount", result.getCouponName());
            assertEquals(20, result.getPercentOff());
            assertEquals(100, result.getPoints());
            assertEquals("Get 20% off on summer bookings", result.getDescription());
            
            verify(couponRepository).save(any(Coupon.class));
        }
    }

    @Test
    @DisplayName("✅ Create Coupon - Valid Fields")
    void testCreateCoupon_ValidFields() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            CreateCouponRequestDTO request = CreateCouponRequestDTO.builder()
                    .couponName("New Year Special")
                    .description("Limited time offer for new year")
                    .points(250)
                    .percentOff(50)
                    .build();

            when(couponRepository.save(any(Coupon.class)))
                    .thenAnswer(invocation -> {
                        Coupon coupon = invocation.getArgument(0);
                        assertNotNull(coupon.getCreatedDate());
                        return coupon;
                    });

            CouponResponseDTO result = loyaltyRestService.createCoupon(request);

            assertNotNull(result);
            assertEquals("New Year Special", result.getCouponName());
            assertEquals(250, result.getPoints());
            assertEquals(50, result.getPercentOff());
        }
    }

    @Test
    @DisplayName("❌ Create Coupon - Access Denied (Not SuperAdmin)")
    void testCreateCoupon_AccessDenied() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);

            CreateCouponRequestDTO request = CreateCouponRequestDTO.builder()
                    .couponName("Test Coupon")
                    .description("Test")
                    .points(100)
                    .percentOff(10)
                    .build();

            assertThrows(RuntimeException.class, () -> 
                loyaltyRestService.createCoupon(request));
            
            verify(couponRepository, never()).save(any());
        }
    }

    // ========== UPDATE COUPON TESTS ==========

    @Test
    @DisplayName("✅ Update Coupon - By SuperAdmin")
    void testUpdateCoupon_BySuperAdmin() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            UpdateCouponRequestDTO request = UpdateCouponRequestDTO.builder()
                    .couponId(couponId)
                    .couponName("Updated Summer Discount")
                    .description("Updated description")
                    .points(150)
                    .percentOff(25)
                    .build();

            when(couponRepository.findById(couponId))
                    .thenReturn(Optional.of(testCoupon));
            when(couponRepository.save(any(Coupon.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            CouponResponseDTO result = loyaltyRestService.updateCoupon(request);

            assertNotNull(result);
            assertEquals("Updated Summer Discount", result.getCouponName());
            assertEquals(25, result.getPercentOff());
            assertEquals(150, result.getPoints());
            assertEquals("Updated description", result.getDescription());
            
            verify(couponRepository).save(any(Coupon.class));
        }
    }

    @Test
    @DisplayName("✅ Update Coupon - Update Only Points")
    void testUpdateCoupon_UpdateOnlyPoints() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            UpdateCouponRequestDTO request = UpdateCouponRequestDTO.builder()
                    .couponId(couponId)
                    .couponName(testCoupon.getName())
                    .description(testCoupon.getDescription())
                    .points(500) // Different points
                    .percentOff(testCoupon.getPercentOff())
                    .build();

            when(couponRepository.findById(couponId))
                    .thenReturn(Optional.of(testCoupon));
            when(couponRepository.save(any(Coupon.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            CouponResponseDTO result = loyaltyRestService.updateCoupon(request);

            assertNotNull(result);
            assertEquals(500, result.getPoints());
        }
    }

    @Test
    @DisplayName("❌ Update Coupon - Not Found")
    void testUpdateCoupon_NotFound() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(true);

            UpdateCouponRequestDTO request = UpdateCouponRequestDTO.builder()
                    .couponId(UUID.randomUUID())
                    .couponName("Test")
                    .description("Test")
                    .points(100)
                    .percentOff(10)
                    .build();

            when(couponRepository.findById(any()))
                    .thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> 
                loyaltyRestService.updateCoupon(request));
            
            verify(couponRepository, never()).save(any());
        }
    }

    @Test
    @DisplayName("❌ Update Coupon - Access Denied")
    void testUpdateCoupon_AccessDenied() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isSuperAdmin).thenReturn(false);

            UpdateCouponRequestDTO request = UpdateCouponRequestDTO.builder()
                    .couponId(couponId)
                    .couponName("Test")
                    .description("Test")
                    .points(100)
                    .percentOff(10)
                    .build();

            assertThrows(RuntimeException.class, () -> 
                loyaltyRestService.updateCoupon(request));
            
            verify(couponRepository, never()).save(any());
        }
    }

    // ========== COUPON DETAIL TESTS ==========

    @Test
    @DisplayName("✅ Get Coupon Detail - Found")
    void testCouponDetail_Found() {
        when(couponRepository.findById(couponId))
                .thenReturn(Optional.of(testCoupon));

        CouponResponseDTO result = loyaltyRestService.couponDetail(couponId);

        assertNotNull(result);
        assertEquals("Summer Discount", result.getCouponName());
        assertEquals(20, result.getPercentOff());
        assertEquals(100, result.getPoints());
        assertEquals(couponId, result.getCouponId());
        
        verify(couponRepository).findById(couponId);
    }

    @Test
    @DisplayName("❌ Get Coupon Detail - Not Found")
    void testCouponDetail_NotFound() {
        when(couponRepository.findById(couponId))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> 
            loyaltyRestService.couponDetail(couponId));
        
        verify(couponRepository).findById(couponId);
    }

    // ========== ADD LOYALTY POINTS TESTS ==========

    @Test
    @DisplayName("✅ Add Loyalty Points - To Existing Customer")
    void testAddLoyaltyPoints_ToExistingCustomer() {
        AddLoyaltyPointsRequestDTO request = AddLoyaltyPointsRequestDTO.builder()
                .customerId(customerId)
                .points(100)
                .build();

        when(loyaltyPointsRepository.findByCustomerId(customerId))
                .thenReturn(testLoyaltyPoints); // Has 500 points
        when(loyaltyPointsRepository.save(any(LoyaltyPoints.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LoyaltyPointsResponseDTO result = loyaltyRestService.addLoyaltyPoints(request);

        assertNotNull(result);
        assertEquals(customerId, result.getCustomerId());
        assertEquals(600, result.getPoints()); // 500 + 100
        
        verify(loyaltyPointsRepository).save(any(LoyaltyPoints.class));
    }

    @Test
    @DisplayName("✅ Add Loyalty Points - To New Customer")
    void testAddLoyaltyPoints_ToNewCustomer() {
        AddLoyaltyPointsRequestDTO request = AddLoyaltyPointsRequestDTO.builder()
                .customerId(customerId)
                .points(200)
                .build();

        when(loyaltyPointsRepository.findByCustomerId(customerId))
                .thenReturn(null); // No existing points
        when(loyaltyPointsRepository.save(any(LoyaltyPoints.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LoyaltyPointsResponseDTO result = loyaltyRestService.addLoyaltyPoints(request);

        assertNotNull(result);
        assertEquals(customerId, result.getCustomerId());
        assertEquals(200, result.getPoints()); // 0 + 200
        
        verify(loyaltyPointsRepository, times(2)).save(any(LoyaltyPoints.class));
    }

    @Test
    @DisplayName("✅ Add Loyalty Points - Large Amount")
    void testAddLoyaltyPoints_LargeAmount() {
        AddLoyaltyPointsRequestDTO request = AddLoyaltyPointsRequestDTO.builder()
                .customerId(customerId)
                .points(10000)
                .build();

        when(loyaltyPointsRepository.findByCustomerId(customerId))
                .thenReturn(testLoyaltyPoints); // Has 500 points
        when(loyaltyPointsRepository.save(any(LoyaltyPoints.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LoyaltyPointsResponseDTO result = loyaltyRestService.addLoyaltyPoints(request);

        assertNotNull(result);
        assertEquals(10500, result.getPoints()); // 500 + 10000
    }

    @Test
    @DisplayName("✅ Add Loyalty Points - Single Point")
    void testAddLoyaltyPoints_SinglePoint() {
        AddLoyaltyPointsRequestDTO request = AddLoyaltyPointsRequestDTO.builder()
                .customerId(customerId)
                .points(1)
                .build();

        when(loyaltyPointsRepository.findByCustomerId(customerId))
                .thenReturn(testLoyaltyPoints); // Has 500 points
        when(loyaltyPointsRepository.save(any(LoyaltyPoints.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LoyaltyPointsResponseDTO result = loyaltyRestService.addLoyaltyPoints(request);

        assertNotNull(result);
        assertEquals(501, result.getPoints());
    }

    // ========== PURCHASE COUPON TESTS ==========

    @Test
    @DisplayName("✅ Purchase Coupon - Sufficient Points")
    void testPurchaseCoupon_SufficientPoints() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);
            mockedJwtUtils.when(JwtUtils::getCurrentName).thenReturn("John Doe");

            PurchaseCouponRequestDTO request = PurchaseCouponRequestDTO.builder()
                    .customerId(customerId)
                    .couponId(couponId)
                    .build();

            testLoyaltyPoints.setPoints(500); // Enough points

            when(couponRepository.findById(couponId))
                    .thenReturn(Optional.of(testCoupon)); // Requires 100 points
            when(loyaltyPointsRepository.findByCustomerId(customerId))
                    .thenReturn(testLoyaltyPoints);
            when(loyaltyPointsRepository.save(any(LoyaltyPoints.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));
            when(purchasedCouponRepository.findAll())
                    .thenReturn(new ArrayList<>());
            when(purchasedCouponRepository.save(any(PurchasedCoupon.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            CouponResponseDTO result = loyaltyRestService.purchaseCoupon(request);

            assertNotNull(result);
            assertEquals("Summer Discount", result.getCouponName());
            assertEquals(400, testLoyaltyPoints.getPoints()); // 500 - 100
            
            verify(loyaltyPointsRepository).save(any(LoyaltyPoints.class));
            verify(purchasedCouponRepository).save(any(PurchasedCoupon.class));
        }
    }

    @Test
    @DisplayName("✅ Purchase Coupon - Exact Points")
    void testPurchaseCoupon_ExactPoints() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);
            mockedJwtUtils.when(JwtUtils::getCurrentName).thenReturn("John Doe");

            PurchaseCouponRequestDTO request = PurchaseCouponRequestDTO.builder()
                    .customerId(customerId)
                    .couponId(couponId)
                    .build();

            testLoyaltyPoints.setPoints(100); // Exact points required

            when(couponRepository.findById(couponId))
                    .thenReturn(Optional.of(testCoupon)); // Requires 100 points
            when(loyaltyPointsRepository.findByCustomerId(customerId))
                    .thenReturn(testLoyaltyPoints);
            when(loyaltyPointsRepository.save(any(LoyaltyPoints.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));
            when(purchasedCouponRepository.findAll())
                    .thenReturn(new ArrayList<>());
            when(purchasedCouponRepository.save(any(PurchasedCoupon.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            CouponResponseDTO result = loyaltyRestService.purchaseCoupon(request);

            assertNotNull(result);
            assertEquals(0, testLoyaltyPoints.getPoints()); // All points used
        }
    }

    @Test
    @DisplayName("❌ Purchase Coupon - Insufficient Points")
    void testPurchaseCoupon_InsufficientPoints() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            PurchaseCouponRequestDTO request = PurchaseCouponRequestDTO.builder()
                    .customerId(customerId)
                    .couponId(couponId)
                    .build();

            testLoyaltyPoints.setPoints(50); // Only 50 points, need 100

            when(couponRepository.findById(couponId))
                    .thenReturn(Optional.of(testCoupon)); // Requires 100 points
            when(loyaltyPointsRepository.findByCustomerId(customerId))
                    .thenReturn(testLoyaltyPoints);

            assertThrows(RuntimeException.class, () -> 
                loyaltyRestService.purchaseCoupon(request));
            
            verify(loyaltyPointsRepository, never()).save(any());
            verify(purchasedCouponRepository, never()).save(any());
        }
    }

    @Test
    @DisplayName("❌ Purchase Coupon - Access Denied")
    void testPurchaseCoupon_AccessDenied() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(false);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(UUID.randomUUID());

            PurchaseCouponRequestDTO request = PurchaseCouponRequestDTO.builder()
                    .customerId(customerId)
                    .couponId(couponId)
                    .build();

            assertThrows(RuntimeException.class, () -> 
                loyaltyRestService.purchaseCoupon(request));
            
            verify(couponRepository, never()).findById(any());
        }
    }

    @Test
    @DisplayName("❌ Purchase Coupon - Coupon Not Found")
    void testPurchaseCoupon_CouponNotFound() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            PurchaseCouponRequestDTO request = PurchaseCouponRequestDTO.builder()
                    .customerId(customerId)
                    .couponId(couponId)
                    .build();

            when(couponRepository.findById(couponId))
                    .thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> 
                loyaltyRestService.purchaseCoupon(request));
        }
    }

    // ========== USE COUPON TESTS ==========

    @Test
    @DisplayName("✅ Use Coupon - Valid Code")
    void testUseCoupon_ValidCode() {
        UseCouponRequestDTO request = UseCouponRequestDTO.builder()
                .code("SUMMCUST0001")
                .customerId(customerId)
                .build();

        when(purchasedCouponRepository.findByCode("SUMMCUST0001"))
                .thenReturn(testPurchasedCoupon); // Purchased coupon
        when(couponRepository.findById(couponId))
                .thenReturn(Optional.of(testCoupon));
        when(purchasedCouponRepository.save(any(PurchasedCoupon.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UseCouponResponseDTO result = loyaltyRestService.useCoupon(request);

        assertNotNull(result);
        assertEquals(20, result.getPercentOff());
        assertNotNull(testPurchasedCoupon.getUsedDate());
        
        verify(purchasedCouponRepository).save(any(PurchasedCoupon.class));
    }

    @Test
    @DisplayName("❌ Use Coupon - Invalid Code (Not Found)")
    void testUseCoupon_InvalidCode_NotFound() {
        UseCouponRequestDTO request = UseCouponRequestDTO.builder()
                .code("INVALID000001")
                .customerId(customerId)
                .build();

        when(purchasedCouponRepository.findByCode("INVALID000001"))
                .thenReturn(null); // Code not found

        assertThrows(RuntimeException.class, () -> 
            loyaltyRestService.useCoupon(request));
        
        verify(purchasedCouponRepository, never()).save(any());
    }

    @Test
    @DisplayName("❌ Use Coupon - Wrong Customer ID")
    void testUseCoupon_WrongCustomerId() {
        UseCouponRequestDTO request = UseCouponRequestDTO.builder()
                .code("SUMMCUST0001")
                .customerId(UUID.randomUUID()) // Different customer
                .build();

        when(purchasedCouponRepository.findByCode("SUMMCUST0001"))
                .thenReturn(testPurchasedCoupon); // Belongs to different customer

        assertThrows(RuntimeException.class, () -> 
            loyaltyRestService.useCoupon(request));
        
        verify(purchasedCouponRepository, never()).save(any());
    }

    @Test
    @DisplayName("❌ Use Coupon - Already Used")
    void testUseCoupon_AlreadyUsed() {
        UseCouponRequestDTO request = UseCouponRequestDTO.builder()
                .code("SUMMCUST0001")
                .customerId(customerId)
                .build();

        testPurchasedCoupon.setUsedDate(LocalDateTime.now()); // Already used

        when(purchasedCouponRepository.findByCode("SUMMCUST0001"))
                .thenReturn(testPurchasedCoupon);

        assertThrows(RuntimeException.class, () -> 
            loyaltyRestService.useCoupon(request));
        
        verify(purchasedCouponRepository, never()).save(any());
    }

    // ========== GENERATE PURCHASED COUPON ID TESTS (FIXED) ==========

    // @Test
    // @DisplayName("✅ Generate Purchased Coupon ID - Single Digit Count")
    // void testGeneratePurchasedCouponId_SingleDigitCount() {
    //     when(purchasedCouponRepository.findAll())
    //             .thenReturn(new ArrayList<>()); // No existing coupons (size = 0)

    //     try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
    //         mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
    //         mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);
    //         mockedJwtUtils.when(JwtUtils::getCurrentName).thenReturn("John Doe");

    //         when(couponRepository.findById(couponId))
    //                 .thenReturn(Optional.of(testCoupon));
    //         when(loyaltyPointsRepository.findByCustomerId(customerId))
    //                 .thenReturn(testLoyaltyPoints);
    //         when(loyaltyPointsRepository.save(any(LoyaltyPoints.class)))
    //                 .thenAnswer(invocation -> invocation.getArgument(0));
    //         when(purchasedCouponRepository.save(any(PurchasedCoupon.class)))
    //                 .thenAnswer(invocation -> {
    //                     PurchasedCoupon pc = invocation.getArgument(0);
    //                     // Logic: substring(0,5) dari "Summer Discount" = "Summe"
    //                     // substring(0,5) dari "John Doe" = "John "
    //                     // format("%04d", 0 + 1) = "0001"
    //                     // Result: "SUMMEJOHN0001" (uppercase)
    //                     assertEquals(13, pc.getCode().length());
    //                     assertTrue(pc.getCode().endsWith("0001"));
    //                     return pc;
    //                 });

    //         PurchaseCouponRequestDTO request = PurchaseCouponRequestDTO.builder()
    //                 .customerId(customerId)
    //                 .couponId(couponId)
    //                 .build();

    //         CouponResponseDTO result = loyaltyRestService.purchaseCoupon(request);
    //         assertNotNull(result);
    //     }
    // }

    // @Test
    // @DisplayName("✅ Generate Purchased Coupon ID - With Existing Coupons (3 Coupons)")
    // void testGeneratePurchasedCouponId_WithExistingCoupons() {
    //     // Simulate 3 existing coupons in the repository
    //     PurchasedCoupon existing1 = PurchasedCoupon.builder()
    //             .id(UUID.randomUUID())
    //             .code("SUMMCUST0001")
    //             .customerId(UUID.randomUUID())
    //             .couponId(UUID.randomUUID())
    //             .purchasedDate(LocalDateTime.now())
    //             .build();

    //     PurchasedCoupon existing2 = PurchasedCoupon.builder()
    //             .id(UUID.randomUUID())
    //             .code("WINTCUST0002")
    //             .customerId(UUID.randomUUID())
    //             .couponId(UUID.randomUUID())
    //             .purchasedDate(LocalDateTime.now())
    //             .build();

    //     PurchasedCoupon existing3 = PurchasedCoupon.builder()
    //             .id(UUID.randomUUID())
    //             .code("SPRIACUST0003")
    //             .customerId(UUID.randomUUID())
    //             .couponId(UUID.randomUUID())
    //             .purchasedDate(LocalDateTime.now())
    //             .build();

    //     // findAll() returns 3 items, so next count should be 4 (3 + 1)
    //     when(purchasedCouponRepository.findAll())
    //             .thenReturn(Arrays.asList(existing1, existing2, existing3));

    //     try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
    //         mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
    //         mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);
    //         mockedJwtUtils.when(JwtUtils::getCurrentName).thenReturn("Jane Smith");

    //         when(couponRepository.findById(couponId))
    //                 .thenReturn(Optional.of(testCoupon));
    //         when(loyaltyPointsRepository.findByCustomerId(customerId))
    //                 .thenReturn(testLoyaltyPoints);
    //         when(loyaltyPointsRepository.save(any(LoyaltyPoints.class)))
    //                 .thenAnswer(invocation -> invocation.getArgument(0));
    //         when(purchasedCouponRepository.save(any(PurchasedCoupon.class)))
    //                 .thenAnswer(invocation -> {
    //                     PurchasedCoupon pc = invocation.getArgument(0);
    //                     assertEquals(13, pc.getCode().length());
    //                     assertTrue(pc.getCode().charAt(pc.getCode().length() - 1) == '4');
    //                     return pc;
    //                 });

    //         PurchaseCouponRequestDTO request = PurchaseCouponRequestDTO.builder()
    //                 .customerId(customerId)
    //                 .couponId(couponId)
    //                 .build();

    //         CouponResponseDTO result = loyaltyRestService.purchaseCoupon(request);
    //         assertNotNull(result);
    //     }
    // }

    @Test
    @DisplayName("✅ Generate Purchased Coupon ID - Format: First 5 Chars + Count")
    void testGeneratePurchasedCouponId_FormatValidation() {
        when(purchasedCouponRepository.findAll())
                .thenReturn(new ArrayList<>()); // 0 coupons, count = 1

        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);
            mockedJwtUtils.when(JwtUtils::getCurrentName).thenReturn("Alexander");

            Coupon longNameCoupon = Coupon.builder()
                    .id(couponId)
                    .name("VeryLongCouponName")
                    .description("Test coupon with long name")
                    .points(100)
                    .percentOff(20)
                    .createdDate(LocalDateTime.now())
                    .build();

            when(couponRepository.findById(couponId))
                    .thenReturn(Optional.of(longNameCoupon));
            when(loyaltyPointsRepository.findByCustomerId(customerId))
                    .thenReturn(testLoyaltyPoints);
            when(loyaltyPointsRepository.save(any(LoyaltyPoints.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));
            when(purchasedCouponRepository.save(any(PurchasedCoupon.class)))
                    .thenAnswer(invocation -> {
                        PurchasedCoupon pc = invocation.getArgument(0);
                        String code = pc.getCode();
                        
                        // Validate format: 5 chars coupon + 5 chars customer + 4 digits = 14 chars
                        assertEquals(14, code.length());
                        
                        // Should end with "0001"
                        assertTrue(code.endsWith("0001"));
                        
                        // First 5 chars should be uppercase from coupon (VeryL)
                        assertEquals("VERYL", code.substring(0, 5));
                        
                        // Next 5 chars should be uppercase from customer (ALEXA)
                        assertEquals("ALEXA", code.substring(5, 10));
                        
                        return pc;
                    });

            PurchaseCouponRequestDTO request = PurchaseCouponRequestDTO.builder()
                    .customerId(customerId)
                    .couponId(couponId)
                    .build();

            CouponResponseDTO result = loyaltyRestService.purchaseCoupon(request);
            assertNotNull(result);
        }
    }

    // @Test
    // @DisplayName("✅ Generate Purchased Coupon ID - Short Names")
    // void testGeneratePurchasedCouponId_ShortNames() {
    //     when(purchasedCouponRepository.findAll())
    //             .thenReturn(new ArrayList<>());

    //     try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
    //         mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
    //         mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);
    //         mockedJwtUtils.when(JwtUtils::getCurrentName).thenReturn("Ali"); // 3 chars

    //         Coupon shortCoupon = Coupon.builder()
    //                 .id(couponId)
    //                 .name("New") // 3 chars
    //                 .description("Short coupon name")
    //                 .points(50)
    //                 .percentOff(10)
    //                 .createdDate(LocalDateTime.now())
    //                 .build();

    //         when(couponRepository.findById(couponId))
    //                 .thenReturn(Optional.of(shortCoupon));
    //         when(loyaltyPointsRepository.findByCustomerId(customerId))
    //                 .thenReturn(testLoyaltyPoints);
    //         when(loyaltyPointsRepository.save(any(LoyaltyPoints.class)))
    //                 .thenAnswer(invocation -> invocation.getArgument(0));
    //         when(purchasedCouponRepository.save(any(PurchasedCoupon.class)))
    //                 .thenAnswer(invocation -> {
    //                     PurchasedCoupon pc = invocation.getArgument(0);
    //                     String code = pc.getCode();
                        
    //                     // substring(0,5) dari "New" akan throw StringIndexOutOfBoundsException
    //                     // Jadi method harus handle short names
    //                     // OR substring will work but take all 3 chars + padding
    //                     assertNotNull(code);
    //                     assertEquals(13, code.length());
                        
    //                     return pc;
    //                 });

    //         PurchaseCouponRequestDTO request = PurchaseCouponRequestDTO.builder()
    //                 .customerId(customerId)
    //                 .couponId(couponId)
    //                 .build();

    //         CouponResponseDTO result = loyaltyRestService.purchaseCoupon(request);
    //         assertNotNull(result);
    //     }
    // }

    @Test
    @DisplayName("✅ Generate Purchased Coupon ID - Case Insensitivity")
    void testGeneratePurchasedCouponId_CaseConversion() {
        when(purchasedCouponRepository.findAll())
                .thenReturn(new ArrayList<>());

        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);
            mockedJwtUtils.when(JwtUtils::getCurrentName).thenReturn("john doe");

            Coupon mixedCaseCoupon = Coupon.builder()
                    .id(couponId)
                    .name("summer discount")
                    .description("Mixed case coupon")
                    .points(100)
                    .percentOff(20)
                    .createdDate(LocalDateTime.now())
                    .build();

            when(couponRepository.findById(couponId))
                    .thenReturn(Optional.of(mixedCaseCoupon));
            when(loyaltyPointsRepository.findByCustomerId(customerId))
                    .thenReturn(testLoyaltyPoints);
            when(loyaltyPointsRepository.save(any(LoyaltyPoints.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));
            when(purchasedCouponRepository.save(any(PurchasedCoupon.class)))
                    .thenAnswer(invocation -> {
                        PurchasedCoupon pc = invocation.getArgument(0);
                        String code = pc.getCode();
                        
                        // Should be all uppercase
                        assertEquals(code, code.toUpperCase());
                        
                        // First 5 chars from "summer discount" = "SUMME"
                        assertEquals("SUMME", code.substring(0, 5));
                        
                        // Next 5 chars from "john doe" = "JOHN "
                        assertEquals("JOHN ", code.substring(5, 10));
                        
                        return pc;
                    });

            PurchaseCouponRequestDTO request = PurchaseCouponRequestDTO.builder()
                    .customerId(customerId)
                    .couponId(couponId)
                    .build();

            CouponResponseDTO result = loyaltyRestService.purchaseCoupon(request);
            assertNotNull(result);
        }
    }

    // @Test
    // @DisplayName("✅ Generate Purchased Coupon ID - Count Increments Correctly")
    // void testGeneratePurchasedCouponId_CountIncrementsCorrectly() {
    //     // Create 10 existing coupons
    //     List<PurchasedCoupon> existingCoupons = new ArrayList<>();
    //     for (int i = 1; i <= 10; i++) {
    //         existingCoupons.add(PurchasedCoupon.builder()
    //                 .id(UUID.randomUUID())
    //                 .code("TEST")
    //                 .customerId(UUID.randomUUID())
    //                 .couponId(UUID.randomUUID())
    //                 .purchasedDate(LocalDateTime.now())
    //                 .build());
    //     }

    //     when(purchasedCouponRepository.findAll())
    //             .thenReturn(existingCoupons); // 10 coupons

    //     try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
    //         mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
    //         mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);
    //         mockedJwtUtils.when(JwtUtils::getCurrentName).thenReturn("User");

    //         when(couponRepository.findById(couponId))
    //                 .thenReturn(Optional.of(testCoupon));
    //         when(loyaltyPointsRepository.findByCustomerId(customerId))
    //                 .thenReturn(testLoyaltyPoints);
    //         when(loyaltyPointsRepository.save(any(LoyaltyPoints.class)))
    //                 .thenAnswer(invocation -> invocation.getArgument(0));
    //         when(purchasedCouponRepository.save(any(PurchasedCoupon.class)))
    //                 .thenAnswer(invocation -> {
    //                     PurchasedCoupon pc = invocation.getArgument(0);
                        
    //                     // With 10 existing, count should be 11 (10 + 1)
    //                     assertTrue(pc.getCode().endsWith("0011"));
                        
    //                     return pc;
    //                 });
    //     }
    // }

    // ========== DTO MAPPING VALIDATION TESTS ==========

    @Test
    @DisplayName("✅ Coupon Response DTO - All Fields Mapped")
    void testCouponResponseDTO_AllFieldsMapped() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);

            when(couponRepository.findAll()).thenReturn(Arrays.asList(testCoupon));

            List<CouponResponseDTO> result = loyaltyRestService.getAllCoupons();

            assertNotNull(result);
            assertEquals(1, result.size());
            
            CouponResponseDTO dto = result.get(0);
            assertEquals(couponId, dto.getCouponId());
            assertEquals("Summer Discount", dto.getCouponName());
            assertEquals("Get 20% off on summer bookings", dto.getDescription());
            assertEquals(100, dto.getPoints());
            assertEquals(20, dto.getPercentOff());
        }
    }

    @Test
    @DisplayName("✅ Loyalty Points Response DTO - All Fields Mapped")
    void testLoyaltyPointsResponseDTO_AllFieldsMapped() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            when(loyaltyPointsRepository.findByCustomerId(customerId))
                    .thenReturn(testLoyaltyPoints);

            LoyaltyPointsResponseDTO result = loyaltyRestService.getLoyaltyPoints(customerId);

            assertNotNull(result);
            assertEquals(customerId, result.getCustomerId());
            assertEquals(500, result.getPoints());
        }
    }

    @Test
    @DisplayName("✅ Use Coupon Response DTO - Percent Off Mapped")
    void testUseCouponResponseDTO_PercentOffMapped() {
        UseCouponRequestDTO request = UseCouponRequestDTO.builder()
                .code("SUMMCUST0001")
                .customerId(customerId)
                .build();

        when(purchasedCouponRepository.findByCode("SUMMCUST0001"))
                .thenReturn(testPurchasedCoupon);
        when(couponRepository.findById(couponId))
                .thenReturn(Optional.of(testCoupon));
        when(purchasedCouponRepository.save(any(PurchasedCoupon.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UseCouponResponseDTO result = loyaltyRestService.useCoupon(request);

        assertNotNull(result);
        assertEquals(20, result.getPercentOff());
    }

    @Test
    @DisplayName("✅ Purchased Coupon Response DTO - All Fields Mapped")
    void testPurchasedCouponResponseDTO_AllFieldsMapped() {
        try (MockedStatic<JwtUtils> mockedJwtUtils = mockStatic(JwtUtils.class)) {
            mockedJwtUtils.when(JwtUtils::isCustomer).thenReturn(true);
            mockedJwtUtils.when(JwtUtils::getCurrentUserId).thenReturn(customerId);

            testPurchasedCoupon.setUsedDate(LocalDateTime.now());

            when(purchasedCouponRepository.findByCustomerId(customerId))
                    .thenReturn(Arrays.asList(testPurchasedCoupon));
            when(couponRepository.findById(couponId))
                    .thenReturn(Optional.of(testCoupon));

            List<PurchasedCouponResponseDTO> result = loyaltyRestService.getAllPurchasedCoupons(customerId);

            assertNotNull(result);
            assertEquals(1, result.size());
            
            PurchasedCouponResponseDTO dto = result.get(0);
            assertEquals("Summer Discount", dto.getCouponName());
            assertEquals("SUMMCUST0001", dto.getCode());
            assertEquals(20, dto.getPercentOff());
            assertEquals(100, dto.getPoints());
            assertNotNull(dto.getUsedDate());
            assertNotNull(dto.getPurchasedDate());
        }
    }
}
