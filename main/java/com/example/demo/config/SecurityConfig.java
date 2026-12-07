
package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import com.example.demo.service.CustomUserDetailsService;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    // PASSWORD ENCODER
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // SECURITY CONFIGURATION
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        // LOGIN SUCCESS HANDLER
        AuthenticationSuccessHandler successHandler =
                (request, response, authentication) -> {

            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(authority ->
                            authority.getAuthority().equals("ROLE_ADMIN"));

            if (isAdmin) {
                response.sendRedirect("/");
            } else {
                response.sendRedirect("/customer/dashboard");
            }
        };

        http
            .userDetailsService(userDetailsService)

            // AUTHORIZATION
            .authorizeHttpRequests(auth -> auth

                // PUBLIC PAGES
                .requestMatchers(
                        "/",
                        "/search",
                        "/login",
                        "/register",
                        "/saveUser",
                        "/css/**",
                        "/js/**",
                        "/images/**"
                ).permitAll()

                // HOTEL REVIEWS
                // Only customers can submit reviews
                .requestMatchers("/hotel/*/review")
                    .hasRole("CUSTOMER")

                // Anyone can view hotel details and reviews
                .requestMatchers("/hotel/**").permitAll()

                // ADMIN ONLY
                .requestMatchers("/dashboard")
                    .hasRole("ADMIN")

                .requestMatchers("/admin/**")
                    .hasRole("ADMIN")

                .requestMatchers("/allBookings")
                    .hasRole("ADMIN")

                .requestMatchers("/deleteBooking/**")
                    .hasRole("ADMIN")

                // CUSTOMER AND ADMIN CAN BOOK
                .requestMatchers("/book/**")
                    .hasAnyRole("CUSTOMER", "ADMIN")

                // CUSTOMER ONLY
                .requestMatchers("/myBookings")
                    .hasRole("CUSTOMER")

                .requestMatchers("/cancelMyBooking/**")
                    .hasRole("CUSTOMER")

                // CUSTOMER DASHBOARD, PROFILE AND PASSWORD
                .requestMatchers("/customer/**")
                    .hasRole("CUSTOMER")

                // BOOKING CONFIRMATION AND PDF DOWNLOAD
                .requestMatchers("/booking/confirmation/**")
                    .hasAnyRole("CUSTOMER", "ADMIN")

                // ALL OTHER AUTHENTICATED PAGES
                .anyRequest().authenticated()
            )

            // LOGIN CONFIGURATION
            .formLogin(form -> form
                    .loginPage("/login")
                    .loginProcessingUrl("/login")
                    .usernameParameter("email")
                    .passwordParameter("password")
                    .successHandler(successHandler)
                    .failureUrl("/login?error=true")
                    .permitAll()
            )

            // LOGOUT CONFIGURATION
            .logout(logout -> logout
                    .logoutUrl("/logout")
                    .logoutSuccessUrl("/login?logout=true")
                    .permitAll()
            );

        return http.build();
    }
}
