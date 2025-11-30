package apap.ti._5.accomodation_2306222771_be.restcontroller;

import apap.ti._5.accomodation_2306222771_be.restdto.BaseResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.coupon.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.coupon.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.loyaltypoints.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.loyaltypoints.*;
import apap.ti._5.accomodation_2306222771_be.restservice.*;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api/loyalty")
public class LoyaltyRestController {
    public static final String ALL_COUPONS = "/coupons";
    public static final String ALL_PURCHASED_COUPONS = "/purchased-coupons/{customerId}";
    public static final String LOYALTY_POINTS = "/points/{customerId}";
    public static final String CREATE_COUPON = "/coupons/create";
    public static final String UPDATE_COUPON = "/coupons/update";
    public static final String DETAIL_COUPON = "/coupons/{couponId}";
    public static final String PURCHASE_COUPON = "/coupons/purchase";
    public static final String ADD_LOYALTY = "/points/add";
    public static final String USE_COUPONS = "/purchased-coupons/use";

    private final LoyaltyRestService loyaltyRestService;

    public LoyaltyRestController(LoyaltyRestService loyaltyRestService) {
        this.loyaltyRestService = loyaltyRestService;
    }

    @GetMapping(ALL_COUPONS)
    public ResponseEntity<BaseResponseDTO<List<CouponResponseDTO>>> getAllAccommodationBookings() {
        var baseResponseDTO = new BaseResponseDTO<List<CouponResponseDTO>>();

        List<CouponResponseDTO> coupons = loyaltyRestService.getAllCoupons();

        baseResponseDTO.setData(coupons);
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setMessage("Coupons retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @GetMapping(ALL_PURCHASED_COUPONS)
    public ResponseEntity<BaseResponseDTO<List<PurchasedCouponResponseDTO>>> getAllPurchasedCoupons(@PathVariable String customerId) {
        var baseResponseDTO = new BaseResponseDTO<List<PurchasedCouponResponseDTO>>();

        try {
            List<PurchasedCouponResponseDTO> coupons = loyaltyRestService.getAllPurchasedCoupons(UUID.fromString(customerId));
            
            baseResponseDTO.setData(coupons);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Purchased Coupons retrieved successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping(LOYALTY_POINTS)
    public ResponseEntity<BaseResponseDTO<LoyaltyPointsResponseDTO>> getLoyaltyPoints(@PathVariable String customerId) {
        var baseResponseDTO = new BaseResponseDTO<LoyaltyPointsResponseDTO>();

        try {
            LoyaltyPointsResponseDTO loyaltyPoints = loyaltyRestService.getLoyaltyPoints(UUID.fromString(customerId));
            
            baseResponseDTO.setData(loyaltyPoints);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Loyalty Points retrieved successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping(CREATE_COUPON)
    public ResponseEntity<BaseResponseDTO<CouponResponseDTO>> createCoupon(@Valid @RequestBody CreateCouponRequestDTO dto) {
        var baseResponseDTO = new BaseResponseDTO<CouponResponseDTO>();

        try {
            CouponResponseDTO createdCoupon = loyaltyRestService.createCoupon(dto);
            
            baseResponseDTO.setData(createdCoupon);
            baseResponseDTO.setStatus(HttpStatus.CREATED.value());
            baseResponseDTO.setMessage("Coupon created successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping(UPDATE_COUPON)
    public ResponseEntity<BaseResponseDTO<CouponResponseDTO>> updateCoupon(@Valid @RequestBody UpdateCouponRequestDTO dto) {
        var baseResponseDTO = new BaseResponseDTO<CouponResponseDTO>();

        try {
            CouponResponseDTO updatedCoupon = loyaltyRestService.updateCoupon(dto);
            
            baseResponseDTO.setData(updatedCoupon);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Coupon updated successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping(DETAIL_COUPON)
    public ResponseEntity<BaseResponseDTO<CouponResponseDTO>> couponDetail(@PathVariable String couponId) {
        var baseResponseDTO = new BaseResponseDTO<CouponResponseDTO>();

        try {
            CouponResponseDTO coupon = loyaltyRestService.couponDetail(UUID.fromString(couponId));
            
            baseResponseDTO.setData(coupon);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Coupon detail retrieved successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping(PURCHASE_COUPON)
    public ResponseEntity<BaseResponseDTO<CouponResponseDTO>> purchaseCoupon(@Valid @RequestBody PurchaseCouponRequestDTO dto) {
        var baseResponseDTO = new BaseResponseDTO<CouponResponseDTO>();

        try {
            CouponResponseDTO purchasedCoupon = loyaltyRestService.purchaseCoupon(dto);
            
            baseResponseDTO.setData(purchasedCoupon);
            baseResponseDTO.setStatus(HttpStatus.CREATED.value());
            baseResponseDTO.setMessage("Coupon purchased successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping(ADD_LOYALTY)
    public ResponseEntity<BaseResponseDTO<LoyaltyPointsResponseDTO>> addLoyaltyPoints(@Valid @RequestBody AddLoyaltyPointsRequestDTO dto, @RequestHeader("x-api-key") String apiKey) {
        var baseResponseDTO = new BaseResponseDTO<LoyaltyPointsResponseDTO>();

        try {
            LoyaltyPointsResponseDTO updatedLoyaltyPoints = loyaltyRestService.addLoyaltyPoints(dto);
            
            baseResponseDTO.setData(updatedLoyaltyPoints);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Loyalty points added successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping(USE_COUPONS)
    public ResponseEntity<BaseResponseDTO<UseCouponResponseDTO>> useCoupon(@Valid @RequestBody UseCouponRequestDTO dto, @RequestHeader("x-api-key") String apiKey) {
        var baseResponseDTO = new BaseResponseDTO<UseCouponResponseDTO>();

        try {
            UseCouponResponseDTO usedCoupon = loyaltyRestService.useCoupon(dto);
            
            baseResponseDTO.setData(usedCoupon);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Coupon used successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }
}
