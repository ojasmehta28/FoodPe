package com.foodpe.backend.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.http.HttpMethod;

@Configuration
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private JwtAuthenticationFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // 🔑 Auth endpoints (login/register) are public
                .requestMatchers("/api/auth/**").permitAll()

                // Allow CORS preflight requests (useful for browser testing)
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // 🔑 User management
                .requestMatchers("/api/users/all").hasRole("ADMIN")
                .requestMatchers("/api/users/**").authenticated()

                // 🔑 Restaurant endpoints
                .requestMatchers(HttpMethod.POST, "/api/restaurants").hasAnyRole("ADMIN", "OWNER") // add new restaurant
                .requestMatchers(HttpMethod.PUT, "/api/restaurants/**/verify").hasRole("ADMIN")     // verify/unverify
                .requestMatchers(HttpMethod.GET, "/api/restaurants/verified").permitAll()           // public list
                .requestMatchers(HttpMethod.GET, "/api/restaurants/city/**").permitAll()            // search by city

                // Make /api/restaurants/all public for listing (avoids 403 when no auth provided).
                // If you intend this endpoint to be admin-only, change back to hasRole("ADMIN").
                .requestMatchers(HttpMethod.GET, "/api/restaurants/all").permitAll()

                // 🔑 Plan endpoints - FIXED ORDER: Specific rules first, general rules last
                .requestMatchers(HttpMethod.GET, "/api/plans").permitAll()                          // GET all plans - public
                .requestMatchers(HttpMethod.GET, "/api/plans/{id}").permitAll()                     // GET single plan - public
                .requestMatchers(HttpMethod.POST, "/api/plans").hasRole("ADMIN")                    // CREATE plan - admin only
                .requestMatchers(HttpMethod.PUT, "/api/plans/{id}").hasRole("ADMIN")                // UPDATE plan - admin only
                .requestMatchers(HttpMethod.DELETE, "/api/plans/{id}").hasRole("ADMIN")             // DELETE plan - admin only

                // 🔑 Subscription endpoints
                .requestMatchers("/api/subscriptions/**").hasAnyRole("ADMIN", "USER")

                // 🔑 Everything else requires login
                .anyRequest().authenticated()
            )
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationProvider(authProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}