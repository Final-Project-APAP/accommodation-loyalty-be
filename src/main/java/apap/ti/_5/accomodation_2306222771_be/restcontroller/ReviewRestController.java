package apap.ti._5.accomodation_2306222771_be.restcontroller;

import apap.ti._5.accomodation_2306222771_be.restdto.BaseResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restservice.*;
import apap.ti._5.accomodation_2306222771_be.restdto.response.review.ReviewResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.request.review.CreateReviewRequestDTO;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.List;
import apap.ti._5.accomodation_2306222771_be.security.jwt.JwtUtils;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;



@RestController
@RequestMapping("/api/review")
public class ReviewRestController {

    public static final String CREATE_REVIEW = "/create";
    public static final String VIEW_REVIEW = "/{id}";

    private final ReviewRestService reviewRestService;

    public ReviewRestController(ReviewRestService reviewRestService) {
        this.reviewRestService = reviewRestService;
    }

    @GetMapping()
    public ResponseEntity<BaseResponseDTO<List<ReviewResponseDTO>>> getAllReviews(
            @RequestParam(required = false) UUID customerId,
            @RequestParam(required = false) String propertyId
        ) {

        try {
            var baseResponseDTO = new BaseResponseDTO<List<ReviewResponseDTO>>();

            List<ReviewResponseDTO> reviews;

            if (customerId != null) {
                if (!JwtUtils.isCustomer()) {
                    throw new RuntimeException("Access denied: Only customers can view their reviews");
                }
                reviews = reviewRestService.getAllReviewsByUserProfileId(customerId);
            } else if (propertyId != null) {
                reviews = reviewRestService.getAllReviewsByPropertyId(propertyId);
            } else {
                throw new RuntimeException("Either customerId or propertyId must be provided");
            }

            baseResponseDTO.setData(reviews);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Reviews retrieved successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);

        } catch (Exception e) {
            var errorResponseDTO = new BaseResponseDTO<List<ReviewResponseDTO>>();
            errorResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            errorResponseDTO.setMessage(e.getMessage());
            errorResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(errorResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }
    
    @GetMapping(VIEW_REVIEW)
    public ResponseEntity<BaseResponseDTO<ReviewResponseDTO>> getReviewById(
            @PathVariable("id") UUID reviewId
    ) {
        try {
            var baseResponseDTO = new BaseResponseDTO<ReviewResponseDTO>();
            ReviewResponseDTO review = reviewRestService.getReviewById(reviewId);

            baseResponseDTO.setData(review);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Review retrieved successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (Exception e) {
            var errorResponseDTO = new BaseResponseDTO<ReviewResponseDTO>();
            errorResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            errorResponseDTO.setMessage(e.getMessage());
            errorResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(errorResponseDTO, HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping(CREATE_REVIEW)
    public ResponseEntity<BaseResponseDTO<ReviewResponseDTO>> createReview(
            @Valid @RequestBody CreateReviewRequestDTO dto,
            BindingResult bindingResult
    ) {
        var baseResponseDTO = new BaseResponseDTO<ReviewResponseDTO>();

        if (bindingResult.hasErrors()) {
            StringBuilder errorMessage = new StringBuilder("Validation errors: ");
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMessage.append(error.getField()).append(" - ").append(error.getDefaultMessage()).append("; ");
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new BaseResponseDTO<ReviewResponseDTO>() {{
                    setStatus(HttpStatus.BAD_REQUEST.value());
                    setMessage(errorMessage.toString());
                    setTimestamp(new Date());
                }}
            );
        }

        try {
            ReviewResponseDTO createdReview = reviewRestService.createReview(dto);

            baseResponseDTO.setData(createdReview);
            baseResponseDTO.setStatus(HttpStatus.CREATED.value());
            baseResponseDTO.setMessage("Review created successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
        } catch (Exception e) {
            var errorResponseDTO = new BaseResponseDTO<ReviewResponseDTO>();
            errorResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            errorResponseDTO.setMessage(e.getMessage());
            errorResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(errorResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }
}