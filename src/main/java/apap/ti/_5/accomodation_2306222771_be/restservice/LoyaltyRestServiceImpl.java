package apap.ti._5.accomodation_2306222771_be.restservice;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.loyaltypoints.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.coupon.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.loyaltypoints.*;
import apap.ti._5.accomodation_2306222771_be.restdto.request.coupon.*;

import org.springframework.stereotype.Service;
import java.time.temporal.ChronoUnit;
import apap.ti._5.accomodation_2306222771_be.security.jwt.JwtUtils;
import java.util.UUID;

@Service
public class LoyaltyRestServiceImpl implements LoyaltyRestService {

    private final CouponRepository couponRepository;
    private final LoyaltyPointsRepository loyaltyPointsRepository;
    private final PurchasedCouponRepository purchasedCouponRepository;

    public LoyaltyRestServiceImpl(CouponRepository couponRepository, LoyaltyPointsRepository loyaltyPointsRepository, PurchasedCouponRepository purchasedCouponRepository) {
        this.couponRepository = couponRepository;
        this.loyaltyPointsRepository = loyaltyPointsRepository;
        this.purchasedCouponRepository = purchasedCouponRepository;
    }

    private CouponResponseDTO convertToCouponDto(Coupon coupon) {
        return CouponResponseDTO.builder()
                .couponId(coupon.getId())
                .couponName(coupon.getName())
                .description(coupon.getDescription())
                .points(coupon.getPoints())
                .percentOff(coupon.getPercentOff())
                .build();
    }

    private UseCouponResponseDTO convertToPurchasedCouponDto(Coupon purchasedCoupon) {
        return UseCouponResponseDTO.builder()
                .percentOff(purchasedCoupon.getPercentOff())
                .build();
    }

    private PurchasedCouponResponseDTO convertToPurchasedDto(Coupon coupon, PurchasedCoupon purchasedCoupon) {
        return PurchasedCouponResponseDTO.builder()
                .couponId(coupon.getId())
                .couponName(coupon.getName())
                .description(coupon.getDescription())
                .points(coupon.getPoints())
                .percentOff(coupon.getPercentOff())
                .code(purchasedCoupon.getCode())
                .purchasedDate(purchasedCoupon.getPurchasedDate().toString())
                .usedDate(purchasedCoupon.getUsedDate() != null ? purchasedCoupon.getUsedDate().toString() : null)
                .build();
    }

    @Override
    public List<CouponResponseDTO> getAllCoupons() {
        if (!JwtUtils.isCustomer() && !JwtUtils.isSuperAdmin()) {
            throw new RuntimeException("Access denied");
        }

        List<Coupon> coupons = couponRepository.findAll();
        return coupons.stream()
                .map(this::convertToCouponDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<PurchasedCouponResponseDTO> getAllPurchasedCoupons(UUID customerId) {
        if (!JwtUtils.isCustomer() && !JwtUtils.getCurrentUserId().equals(customerId)) {
            throw new RuntimeException("Access denied");
        }
        
        List<PurchasedCoupon> purchasedCoupons = purchasedCouponRepository.findByCustomerId(customerId);
        List<Coupon> coupons = new ArrayList<>();

        for (PurchasedCoupon pc : purchasedCoupons) {
            for (Coupon c : couponRepository.findAll()) {
                if (c.getId().equals(pc.getCouponId())) {
                    coupons.add(c);
                    break;
                }
            }
        }
        
        return coupons.stream()
                .map(coupon -> {
                    PurchasedCoupon matchingPurchasedCoupon = purchasedCoupons.stream()
                            .filter(pc -> pc.getCouponId().equals(coupon.getId()))
                            .findFirst()
                            .orElse(null);
                    return convertToPurchasedDto(coupon, matchingPurchasedCoupon);
                })
                .collect(Collectors.toList());
    }

    @Override
    public LoyaltyPointsResponseDTO getLoyaltyPoints(UUID customerId) {
        if (!JwtUtils.isCustomer() && !JwtUtils.getCurrentUserId().equals(customerId)) {
            throw new RuntimeException("Access denied");
        }

        LoyaltyPoints loyaltyPoints = loyaltyPointsRepository.findByCustomerId(customerId);

        if (loyaltyPoints == null) {
            loyaltyPoints = LoyaltyPoints.builder()
                    .customerId(customerId)
                    .points(0)
                    .build();
            loyaltyPointsRepository.save(loyaltyPoints);
        }

        return LoyaltyPointsResponseDTO.builder()
                .customerId(loyaltyPoints.getCustomerId())
                .points(loyaltyPoints.getPoints())
                .build();
    }   

    @Override
    public CouponResponseDTO createCoupon(CreateCouponRequestDTO createCouponRequestDTO) {
        if (!JwtUtils.isSuperAdmin()) {
            throw new RuntimeException("Access denied");
        }

        Coupon coupon = Coupon.builder()
                .name(createCouponRequestDTO.getCouponName())
                .description(createCouponRequestDTO.getDescription())
                .points(createCouponRequestDTO.getPoints())
                .percentOff(createCouponRequestDTO.getPercentOff())
                .createdDate(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS))
                .build();
        couponRepository.save(coupon);
        return convertToCouponDto(coupon);
    }

    @Override
    public CouponResponseDTO updateCoupon(UpdateCouponRequestDTO updateCouponRequestDTO) {
        if (!JwtUtils.isSuperAdmin()) {
            throw new RuntimeException("Access denied");
        }

        Coupon coupon = couponRepository.findById(updateCouponRequestDTO.getCouponId()).orElseThrow();
        coupon.setName(updateCouponRequestDTO.getCouponName());
        coupon.setDescription(updateCouponRequestDTO.getDescription());
        coupon.setPoints(updateCouponRequestDTO.getPoints());
        coupon.setPercentOff(updateCouponRequestDTO.getPercentOff());
        coupon.setUpdatedDate(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        couponRepository.save(coupon);
        return convertToCouponDto(coupon);
    }

    @Override
    public CouponResponseDTO couponDetail(UUID couponId) {
        Coupon coupon = couponRepository.findById(couponId).orElseThrow();
        return convertToCouponDto(coupon);
    }

    @Override
    public LoyaltyPointsResponseDTO addLoyaltyPoints(AddLoyaltyPointsRequestDTO addLoyaltyPointsRequestDTO) {
        LoyaltyPoints loyaltyPoints = loyaltyPointsRepository.findByCustomerId(addLoyaltyPointsRequestDTO.getCustomerId());
        if (loyaltyPoints == null) {
            loyaltyPoints = LoyaltyPoints.builder()
                    .customerId(addLoyaltyPointsRequestDTO.getCustomerId())
                    .points(0)
                    .build();
            loyaltyPointsRepository.save(loyaltyPoints);
        }
        
        loyaltyPoints.setPoints(loyaltyPoints.getPoints() + addLoyaltyPointsRequestDTO.getPoints());
        loyaltyPointsRepository.save(loyaltyPoints);
        return LoyaltyPointsResponseDTO.builder()
                .customerId(loyaltyPoints.getCustomerId())
                .points(loyaltyPoints.getPoints())
                .build();
    }

    @Override
    public CouponResponseDTO purchaseCoupon(PurchaseCouponRequestDTO purchaseCouponRequestDTO) {
        if (!JwtUtils.isCustomer() && !JwtUtils.getCurrentUserId().equals(purchaseCouponRequestDTO.getCustomerId())) {
            throw new RuntimeException("Access denied");
        }

        Coupon coupon = couponRepository.findById(purchaseCouponRequestDTO.getCouponId()).orElseThrow();
        LoyaltyPoints loyaltyPoints = loyaltyPointsRepository.findByCustomerId(purchaseCouponRequestDTO.getCustomerId());

        if (loyaltyPoints.getPoints() < coupon.getPoints()) {
            throw new RuntimeException("Insufficient loyalty points");
        }

        loyaltyPoints.setPoints(loyaltyPoints.getPoints() - coupon.getPoints());
        loyaltyPointsRepository.save(loyaltyPoints);

        PurchasedCoupon purchasedCoupon = PurchasedCoupon.builder()
                .code(generatePurchasedCouponId(coupon.getName(), JwtUtils.getCurrentName()))
                .couponId(coupon.getId())
                .customerId(purchaseCouponRequestDTO.getCustomerId())
                .purchasedDate(LocalDateTime.now())
                .build();

        purchasedCouponRepository.save(purchasedCoupon);
        return convertToCouponDto(coupon);
    }

    private String generatePurchasedCouponId(String couponName, String customerName) {
        int purchasedCouponCount = purchasedCouponRepository.findAll().size();
        return couponName.substring(0, 5).toUpperCase() +
               customerName.substring(0, 5).toUpperCase() +
               String.format("%04d", purchasedCouponCount + 1);
    }

    @Override
    public UseCouponResponseDTO useCoupon(UseCouponRequestDTO useCouponRequestDTO) {
        PurchasedCoupon purchasedCoupon = purchasedCouponRepository.findByCode(useCouponRequestDTO.getCode());

        if (purchasedCoupon == null || !purchasedCoupon.getCustomerId().equals(useCouponRequestDTO.getCustomerId()) || purchasedCoupon.getUsedDate() != null) {
            throw new RuntimeException("Invalid coupon code");
        }
        
        purchasedCoupon.setUsedDate(LocalDateTime.now());
        purchasedCouponRepository.save(purchasedCoupon);
        Coupon coupon = couponRepository.findById(purchasedCoupon.getCouponId()).orElseThrow();
        return convertToPurchasedCouponDto(coupon);
    }
}
