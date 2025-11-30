package apap.ti._5.accomodation_2306222771_be.restdto.response.profile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoDTO {
    private UUID id;
    private String username;
    private String name;
    private String email;
    private String role;
    private Long saldo;
    private Boolean gender;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
