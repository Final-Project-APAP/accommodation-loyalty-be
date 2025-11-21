package apap.ti._5.accomodation_2306222771_be.client;

import apap.ti._5.accomodation_2306222771_be.restdto.BaseResponseDTO;
import apap.ti._5.accomodation_2306222771_be.restdto.response.profile.UserInfoDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileServiceClient {

    private final RestTemplate restTemplate;

    @Value("${profile.service.url}")
    private String profileServiceUrl;

    @Value("${profile.service.validate-endpoint}")
    private String validateEndpoint;

    /**
     * Validate JWT token and get user information
     *
     * @param token JWT token (with or without "Bearer " prefix)
     * @return UserInfoDTO if token is valid
     * @throws RuntimeException if token is invalid or service is unavailable
     */
    public UserInfoDTO validateToken(String token) {
        try {
            // Ensure token has "Bearer " prefix
            String bearerToken = token.startsWith("Bearer ") ? token : "Bearer " + token;

            // Build request URL
            String url = profileServiceUrl + validateEndpoint;

            // Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", bearerToken);

            // Create request entity
            HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

            // Make request
            ResponseEntity<BaseResponseDTO<UserInfoDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                new ParameterizedTypeReference<BaseResponseDTO<UserInfoDTO>>() {}
            );

            // Extract user data from response
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return response.getBody().getData();
            }

            throw new RuntimeException("Failed to validate token: Invalid response from profile service");

        } catch (HttpClientErrorException.Unauthorized e) {
            log.error("Token validation failed: Unauthorized - {}", e.getMessage());
            throw new RuntimeException("Invalid or expired token", e);
        } catch (HttpClientErrorException e) {
            log.error("Token validation failed: HTTP {} - {}", e.getStatusCode(), e.getMessage());
            throw new RuntimeException("Failed to validate token: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Token validation failed: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to communicate with profile service", e);
        }
    }

    /**
     * Check if a token is valid without throwing exceptions
     *
     * @param token JWT token
     * @return true if token is valid, false otherwise
     */
    public boolean isTokenValid(String token) {
        try {
            validateToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
