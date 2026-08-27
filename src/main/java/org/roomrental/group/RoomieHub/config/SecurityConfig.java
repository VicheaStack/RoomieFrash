package org.roomrental.group.RoomieHub.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;

    public SecurityConfig(OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler) {
        this.oAuth2LoginSuccessHandler = oAuth2LoginSuccessHandler;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/oauth2/**", "/login/**").permitAll()
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        .requestMatchers("/api/auth/oauth-role").permitAll()
                        .requestMatchers("/api/auth/me").authenticated()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**").permitAll()

                        // Public registration
                        .requestMatchers(HttpMethod.POST, "/api/users/tenant", "/api/users/owner").permitAll()

                        // Only Admin can create Admin
                        .requestMatchers(HttpMethod.POST, "/api/users/admin").hasRole("ADMIN")

                        // Rooms
                        .requestMatchers(HttpMethod.GET, "/api/v1/room", "/api/v1/room/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/room/search").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/room").hasRole("OWNER")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/room/**").hasRole("OWNER")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/room/**").hasRole("OWNER")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/room/{id}/status").permitAll()

                        // Reviews
                        .requestMatchers(HttpMethod.GET, "/api/reviews", "/api/reviews/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/reviews").hasRole("RENTER")
                        .requestMatchers(HttpMethod.PUT, "/api/reviews/*/owner-response").hasRole("OWNER")
                        .requestMatchers(HttpMethod.PUT, "/api/reviews/**").hasRole("RENTER")
                        .requestMatchers(HttpMethod.DELETE, "/api/reviews/**").hasRole("RENTER")

                        // Owner Profiles
                        .requestMatchers(HttpMethod.GET, "/api/owner-profiles", "/api/owner-profiles/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/owner-profiles/*/rate").hasRole("RENTER")
                        .requestMatchers(HttpMethod.PUT, "/api/owner-profiles/**").hasRole("OWNER")
                        .requestMatchers(HttpMethod.DELETE, "/api/owner-profiles/**").hasRole("OWNER")

                        // Amenities (Admin only)
                        .requestMatchers(HttpMethod.GET, "/api/v1/Amenity", "/api/v1/Amenity/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/Amenity/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/Amenity/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/Amenity/**").hasRole("ADMIN")

                        // Photos
                        .requestMatchers(HttpMethod.GET, "/api/photos", "/api/photos/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/photos").hasRole("OWNER")
                        .requestMatchers(HttpMethod.PUT, "/api/photos/**").hasRole("OWNER")
                        .requestMatchers(HttpMethod.DELETE, "/api/photos/**").hasRole("OWNER")

                        // Favorites
                        .requestMatchers(HttpMethod.GET, "/api/favorites/check").permitAll()
                        .requestMatchers("/api/favorites/**").hasRole("RENTER")

                        // CDN
                        .requestMatchers(HttpMethod.POST, "/api/cdn/upload").authenticated()

                        // Bookings
                        .requestMatchers(HttpMethod.POST, "/api/v1/bookings").hasRole("RENTER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/bookings", "/api/v1/bookings/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/bookings/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/v1/bookings/**").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/bookings/*/approve").hasRole("OWNER")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/bookings/*/reject").hasRole("OWNER")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/bookings/*/complete").hasRole("OWNER")

                        // ========== MODERATOR PANEL (Admin only) ==========
                        .requestMatchers("/api/v1/moderator/**").hasRole("ADMIN")

                        // ========== ADMIN only ==========
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/settings/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/AdminProfile/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/AuditLog/**").hasRole("ADMIN")

                        // Users
                        .requestMatchers(HttpMethod.GET, "/api/users").permitAll()    // fix need change into admin
                        .requestMatchers(HttpMethod.GET, "/api/users/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/users/**").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/api/users/{id}/active-status").permitAll()        // fix need change into admin
                        .requestMatchers(HttpMethod.DELETE, "/api/users/**").hasRole("ADMIN")  // ← FIXED

                        .requestMatchers("/api/conversations/**").authenticated()
                        .requestMatchers("/api/notifications/**").authenticated()

                        .anyRequest().authenticated()
                )
                .oauth2Login(oauth2 -> oauth2
                        .successHandler(oAuth2LoginSuccessHandler)
                        .failureUrl("http://localhost:5173/login?error")
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("http://localhost:5173")
                        .deleteCookies("JSESSIONID")
                        .invalidateHttpSession(true)
                );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(List.of(
                "http://localhost:5173",
                "http://localhost:3000",
                "http://127.0.0.1:5173",
                "http://127.0.0.1:3000"
        ));

        config.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"
        ));

        config.setAllowedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type",
                "X-Requested-With",
                "Accept",
                "Origin"
        ));

        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}