// package com.foodpe.backend.security;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.security.authentication.AuthenticationManager;
// import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
// import org.springframework.security.config.Customizer;
// import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
// import org.springframework.security.config.annotation.web.builders.HttpSecurity;
// import org.springframework.security.config.http.SessionCreationPolicy;
// import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.security.web.SecurityFilterChain;
// // import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// import org.springframework.http.HttpMethod;

// @Configuration
// public class SecurityConfig {

//     @Autowired
//     private CustomUserDetailsService userDetailsService;

//     // ❌ Disabled JWT for now
//     // @Autowired
//     // private JwtAuthenticationFilter jwtAuthFilter;

//     @Bean
//     public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//         http
//             .csrf(csrf -> csrf.disable())
//             .authorizeHttpRequests(auth -> auth
//                 .requestMatchers("/api/auth/**").permitAll()
//                 .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

//                 .requestMatchers("/api/users/all").hasRole("ADMIN")
//                 .requestMatchers("/api/users/**").authenticated()

//                 .requestMatchers(HttpMethod.POST, "/api/restaurants").hasAnyRole("ADMIN", "OWNER")
//                 .requestMatchers(HttpMethod.PUT, "/api/restaurants/**/verify").hasRole("ADMIN")
//                 .requestMatchers(HttpMethod.GET, "/api/restaurants/verified").permitAll()
//                 .requestMatchers(HttpMethod.GET, "/api/restaurants/city/**").permitAll()
//                 .requestMatchers(HttpMethod.GET, "/api/restaurants/all").permitAll()

//                 .requestMatchers(HttpMethod.GET, "/api/plans").permitAll()
//                 .requestMatchers(HttpMethod.GET, "/api/plans/{id}").permitAll()
//                 .requestMatchers(HttpMethod.POST, "/api/plans").hasRole("ADMIN")
//                 .requestMatchers(HttpMethod.PUT, "/api/plans/{id}").hasRole("ADMIN")
//                 .requestMatchers(HttpMethod.DELETE, "/api/plans/{id}").hasRole("ADMIN")

//                 .requestMatchers("/api/subscriptions/**").hasAnyRole("ADMIN", "USER")

//                 .anyRequest().authenticated()
//             )
//             .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//             .authenticationProvider(authProvider())

//             // ✅ Enable Basic Auth (new way, not deprecated)
//             .httpBasic(Customizer.withDefaults());

//         return http.build();
//     }

//     @Bean
//     public DaoAuthenticationProvider authProvider() {
//         DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
//         authProvider.setUserDetailsService(userDetailsService);
//         authProvider.setPasswordEncoder(passwordEncoder());
//         return authProvider;
//     }

//     @Bean
//     public PasswordEncoder passwordEncoder() {
//         return new BCryptPasswordEncoder();
//     }

//     @Bean
//     public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
//         return config.getAuthenticationManager();
//     }
// }
