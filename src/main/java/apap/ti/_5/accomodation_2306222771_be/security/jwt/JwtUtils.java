package apap.ti._5.accomodation_2306222771_be.security.jwt;

import apap.ti._5.accomodation_2306222771_be.restdto.response.profile.UserInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
@Slf4j
public class JwtUtils {

    /**
     * ✅ Get current user from SecurityContext
     * @return UserInfoDTO if authenticated, null if not
     */
    public static UserInfoDTO getCurrentUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();
                
                if (principal instanceof UserInfoDTO) {
                    return (UserInfoDTO) principal;
                }
            }
            
            return null;
        } catch (Exception e) {
            log.error("Error getting current user from SecurityContext", e);
            return null;
        }
    }

    /**
     * ✅ Get current user ID
     * @return User ID jika authenticated
     */
    public static UUID getCurrentUserId() {
        UserInfoDTO user = getCurrentUser();
        return user != null ? user.getId() : null;
    }

    /**
     * ✅ Get current username
     * @return Username jika authenticated
     */
    public static String getCurrentUsername() {
        UserInfoDTO user = getCurrentUser();
        return user != null ? user.getUsername() : null;
    }

    /**
     * ✅ Get current user email
     * @return Email jika authenticated
     */
    public static String getCurrentUserEmail() {
        UserInfoDTO user = getCurrentUser();
        return user != null ? user.getEmail() : null;
    }

    /**
     * ✅ Get current user role
     * @return Role jika authenticated
     */
    public static String getCurrentUserRole() {
        UserInfoDTO user = getCurrentUser();
        return user != null ? user.getRole() : null;
    }

    public static String getCurrentName() {
        UserInfoDTO user = getCurrentUser();
        return user != null ? user.getName() : null;
    }

    /**
     * ✅ Check if user is authenticated
     * @return true jika user authenticated
     */
    public static boolean isAuthenticated() {
        return getCurrentUser() != null;
    }

    /**
     * ✅ Check if current user has specific role
     * @param role Role to check
     * @return true jika user punya role tersebut
     */
    public static boolean hasRole(String role) {
        String currentRole = getCurrentUserRole();
        return currentRole != null && currentRole.equals(role);
    }

    /**
     * ✅ Check if current user is Admin
     * @return true jika user adalah Admin
     */
    public static boolean isSuperAdmin() {
        return hasRole("SUPERADMIN");
    }

    /**
     * ✅ Check if current user is User
     * @return true jika user adalah User
     */
    public static boolean isCustomer() {
        return hasRole("CUSTOMER");
    }

    public static boolean isAccommodationOwner() {
        return hasRole("ACCOMMODATION_OWNER");
    }
}
