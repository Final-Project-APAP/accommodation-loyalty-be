package apap.ti._5.accomodation_2306222771_be.restservice;

import java.util.List;

import apap.ti._5.accomodation_2306222771_be.restdto.request.coupon.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.loyaltypoints.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.coupon.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.loyaltypoints.*;

import java.util.UUID;

public interface LoyaltyRestService {
    List<CouponResponseDTO> getAllCoupons();

    List<PurchasedCouponResponseDTO> getAllPurchasedCoupons(UUID customerId);

    LoyaltyPointsResponseDTO getLoyaltyPoints(UUID customerId);

    CouponResponseDTO createCoupon(CreateCouponRequestDTO createCouponRequestDTO);

    CouponResponseDTO purchaseCoupon(PurchaseCouponRequestDTO purchaseCouponRequestDTO);

    UseCouponResponseDTO useCoupon(UseCouponRequestDTO useCouponRequestDTO);

    CouponResponseDTO updateCoupon(UpdateCouponRequestDTO updateCouponRequestDTO);

    CouponResponseDTO couponDetail(UUID couponId);

    LoyaltyPointsResponseDTO addLoyaltyPoints(AddLoyaltyPointsRequestDTO addLoyaltyPointsRequestDTO);
}
