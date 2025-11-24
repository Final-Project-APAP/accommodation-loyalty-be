package apap.ti._5.accomodation_2306222771_be.security.apikey;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@Slf4j
public class ApiKeyFilter extends OncePerRequestFilter {

    @Value("${app.api-key:AKC_2306222771_ABCD1234_XYZ890_RANDOMKEY_9988QWERTY}")
    private String validApiKey;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        log.debug("🔍 Checking path: {} method: {}", path, method);

        // ✅ FIX: Perbaiki parenthesis logic
        boolean isApiKeyEndpoint =
                // Loyalty: add points
                (path.startsWith("/api/loyalty/points") && method.equals("POST")) ||
                // Loyalty: use purchased coupon
                (path.startsWith("/api/loyalty/purchased-coupons/use") && method.equals("POST")) ||
                // Booking payment status
                ((path.startsWith("/api/bookings/status/pay") ||
                  path.startsWith("/api/bookings/status/cancel") ||
                  path.startsWith("/api/bookings/status/refund")) &&
                 (method.equals("PUT") || method.equals("POST")));

        if (isApiKeyEndpoint) {
            log.info("🔐 API_KEY endpoint detected: {} {}", method, path);

            String apiKey = request.getHeader("x-api-key");

            if (apiKey == null || apiKey.isEmpty()) {
                log.warn("❌ Missing API_KEY header");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"status\":401,\"message\":\"Missing API Key in header\"}");
                return;
            }

            if (!apiKey.equals(validApiKey)) {
                log.warn("❌ Invalid API_KEY. Received: {}, Expected: {}", apiKey, validApiKey);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"status\":401,\"message\":\"Invalid API Key\"}");
                return;
            }

            log.info("✅ Valid API_KEY accepted");

            // ✅ Set authentication untuk Bill Service
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(
                            "bill-service",
                            null,
                            List.of()
                    );

            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        filterChain.doFilter(request, response);
    }
}
