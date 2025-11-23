package apap.ti._5.accomodation_2306222771_be.restcontroller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.accomodation_2306222771_be.restdto.response.profile.UserInfoDTO;
import apap.ti._5.accomodation_2306222771_be.client.ProfileServiceClient;

import java.util.Map;
@RestController
@RequestMapping("/api/debug")
public class DebugController {

    private final ProfileServiceClient profileServiceClient;

    public DebugController(ProfileServiceClient profileServiceClient) {
        this.profileServiceClient = profileServiceClient;
    }

    @GetMapping("/token-info")
    public ResponseEntity<?> getTokenInfo(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            UserInfoDTO userInfo = profileServiceClient.validateToken(token);
            
            return ResponseEntity.ok(Map.of(
                "id", userInfo.getId(),
                "username", userInfo.getUsername(),
                "email", userInfo.getEmail(),
                "role", userInfo.getRole()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "error", e.getMessage()
            ));
        }
    }
}
