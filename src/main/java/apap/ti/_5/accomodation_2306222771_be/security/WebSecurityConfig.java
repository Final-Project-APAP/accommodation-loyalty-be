package apap.ti._5.accomodation_2306222771_be.security;

import apap.ti._5.accomodation_2306222771_be.security.jwt.JwtValidationFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;
import apap.ti._5.accomodation_2306222771_be.security.apikey.ApiKeyFilter;


@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    @Autowired
    private JwtValidationFilter jwtValidationFilter;

    @Autowired
    private ApiKeyFilter apiKeyFilter;

    @Bean
    @Order(1)
    public SecurityFilterChain jwtFilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/**")
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(requests -> requests
                // ✅ API_KEY endpoints - BEFORE other endpoints
                .requestMatchers(HttpMethod.POST, "/api/loyalty/points/add")
                    .permitAll()
                .requestMatchers(HttpMethod.POST, "/api/loyalty/purchased-coupons/use")
                    .permitAll()
                .requestMatchers(HttpMethod.PUT, "/api/bookings/status/pay")
                    .permitAll()
                .requestMatchers(HttpMethod.POST, "/api/bookings/status/pay")
                    .permitAll()
                .requestMatchers(HttpMethod.PUT, "/api/bookings/status/cancel")
                    .permitAll()
                .requestMatchers(HttpMethod.POST, "/api/bookings/status/cancel")
                    .permitAll()
                .requestMatchers(HttpMethod.PUT, "/api/bookings/status/refund")
                    .permitAll()
                .requestMatchers(HttpMethod.POST, "/api/bookings/status/refund")
                    .permitAll()
                
                // ✅ Property endpoints
                .requestMatchers(HttpMethod.POST, "/api/property/create")
                    .hasAnyRole("ACCOMMODATION_OWNER", "SUPERADMIN")
                
                .requestMatchers(HttpMethod.GET, "/api/property/update/**")
                    .hasAnyRole("ACCOMMODATION_OWNER", "SUPERADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/property/update")
                    .hasAnyRole("ACCOMMODATION_OWNER", "SUPERADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/property/delete", "/api/property/delete/**")
                    .hasAnyRole("ACCOMMODATION_OWNER", "SUPERADMIN")
                .requestMatchers(HttpMethod.GET, "/api/property/updateroom/**")
                    .hasAnyRole("ACCOMMODATION_OWNER", "SUPERADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/property/updateroom")
                    .hasAnyRole("ACCOMMODATION_OWNER", "SUPERADMIN")
                .requestMatchers(HttpMethod.POST, "/api/property/maintenance/**")
                    .hasAnyRole("ACCOMMODATION_OWNER", "SUPERADMIN")
                
                .requestMatchers(HttpMethod.GET, "/api/property", "/api/property/**")
                    .hasAnyRole("ACCOMMODATION_OWNER", "SUPERADMIN", "CUSTOMER")
                
                // ✅ Step 2: Get room detail dari property detail (CUSTOMER only)
                // ✅ FIXED: Change pattern dari /create/** ke /create/{id} more specific
                .requestMatchers(HttpMethod.GET, "/api/bookings/create")
                    .hasRole("CUSTOMER")
                
                // ✅ PENTING: GET /api/bookings/create/{roomId} - Get room detail (dengan JWT)
                .requestMatchers(HttpMethod.GET, "/api/bookings/create/**")
                    .hasRole("CUSTOMER")

                // ✅ PENTING: GET /api/bookings/roomtypes/{propertyId}
                .requestMatchers(HttpMethod.GET, "/api/bookings/roomtypes/**")
                    .hasRole("CUSTOMER")
                
                // ✅ PENTING: GET /api/bookings/rooms/{roomTypeId}
                .requestMatchers(HttpMethod.GET, "/api/bookings/rooms/**")
                    .hasRole("CUSTOMER")
                
                // ✅ Step 3: Create booking
                .requestMatchers(HttpMethod.POST, "/api/bookings/create")
                    .hasRole("CUSTOMER")
                
                // ✅ PENTING: GET /api/bookings/update/{bookingId} - Get booking detail untuk edit (dengan JWT)
                .requestMatchers(HttpMethod.GET, "/api/bookings/update/**")
                    .hasRole("CUSTOMER")

                // ✅ PENTING: PUT /api/bookings/update - Update booking
                .requestMatchers(HttpMethod.PUT, "/api/bookings/update")
                    .hasRole("CUSTOMER")
                
                // ✅ Chart/statistic untuk ACCOMMODATION_OWNER
                .requestMatchers(HttpMethod.GET, "/api/bookings/chart**")
                    .hasAnyRole("ACCOMMODATION_OWNER")
                
                // ✅ Get all bookings & detail (ACCOMMODATION_OWNER, SUPERADMIN, CUSTOMER)
                // ✅ MUST come AFTER more specific patterns like /create/*, /update/*, /chart**
                .requestMatchers(HttpMethod.GET, "/api/bookings", "/api/bookings/**")
                    .hasAnyRole("ACCOMMODATION_OWNER", "SUPERADMIN", "CUSTOMER")
                
                // ✅ Review endpoints
                .requestMatchers(HttpMethod.POST, "/api/review/create")
                    .hasRole("CUSTOMER")
                .requestMatchers(HttpMethod.GET, "/api/review", "/api/review/**")
                    .hasAnyRole("ACCOMMODATION_OWNER", "SUPERADMIN", "CUSTOMER")

                // ✅ Loyalty endpoints - JWT required
                .requestMatchers(HttpMethod.GET, "/api/loyalty/purchased-coupons/**", "/api/loyalty/points/**")
                    .hasRole("CUSTOMER")
                .requestMatchers(HttpMethod.POST, "/api/loyalty/coupons/create")
                    .hasRole("SUPERADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/loyalty/coupons/update")
                    .hasRole("SUPERADMIN")
                .requestMatchers(HttpMethod.POST, "/api/loyalty/coupons/purchase")
                    .hasRole("CUSTOMER")
                
                .requestMatchers(HttpMethod.GET, "/api/loyalty/coupons/update/**")
                    .hasRole("SUPERADMIN")
                
                .requestMatchers(HttpMethod.GET, "/api/loyalty/coupons", "/api/loyalty/coupons/**")
                    .hasAnyRole("CUSTOMER", "SUPERADMIN")

                .anyRequest().authenticated()
            )
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(apiKeyFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtValidationFilter, UsernamePasswordAuthenticationFilter.class)
            .exceptionHandling(e -> e
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write(
                        "{\"status\": 403, \"message\": \"Anda Tidak Memiliki Akses ke Endpoint Ini!\"}"
                    );
                })
            );

        return http.build();
    }
}
