package com.example.controller.config;

import com.example.controller.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {
    
    /**
     * BCrypt Password Encoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    /**
     * DAO Authentication Provider
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(UserService userService) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }
    
    /**
     * Security Filter Chain
     * Định nghĩa access rules cho toàn bộ ứng dụng
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, DaoAuthenticationProvider authenticationProvider) throws Exception {
        http
                .authenticationProvider(authenticationProvider)
                .authorizeHttpRequests(authz -> authz
                        // PUBLIC ACCESS - Không cần login
                        .requestMatchers("/", "/home", "/register", "/login", "/error").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
                        
                        // PRODUCTS - Public view, role-based add/edit/delete
                        .requestMatchers("GET", "/products").permitAll()
                        .requestMatchers("GET", "/products/**").permitAll()
                        .requestMatchers("POST", "/products/add").hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers("GET", "/products/add").hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers("GET", "/products/edit/**").hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers("POST", "/products/update/**").hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers("GET", "/products/delete/**").hasRole("ADMIN")
                        
                        // CATEGORIES - Public view, role-based add/edit/delete
                        .requestMatchers("GET", "/categories").permitAll()
                        .requestMatchers("GET", "/categories/**").permitAll()
                        .requestMatchers("POST", "/categories/add").hasRole("ADMIN")
                        .requestMatchers("GET", "/categories/add").hasRole("ADMIN")
                        .requestMatchers("GET", "/categories/edit/**").hasRole("ADMIN")
                        .requestMatchers("POST", "/categories/update/**").hasRole("ADMIN")
                        .requestMatchers("GET", "/categories/delete/**").hasRole("ADMIN")
                        
                        // CART - Authenticated users
                        .requestMatchers("/cart/**").authenticated()
                        
                        // CHECKOUT - Authenticated users
                        .requestMatchers("/checkout/**").authenticated()
                        
                        // LOYALTY - Public lookup (any visitor)
                        .requestMatchers("GET", "/loyalty", "/loyalty/lookup").permitAll()
                        .requestMatchers("GET", "/checkout/check-points").permitAll()
                        
                        // POINTS/REWARDS/VOUCHER - Only USER role
                        .requestMatchers("/user/points/**").hasRole("USER")
                        .requestMatchers("/user/redeem/**").hasRole("USER")
                        .requestMatchers("/voucher/**").hasRole("USER")
                        .requestMatchers("/rewards/**").hasRole("USER")
                        
                        // ADMIN PANEL - Only ADMIN
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        
                        // MANAGER PANEL - Only MANAGER
                        .requestMatchers("/manager/**").hasRole("MANAGER")
                        
                        // USER PROFILE - Authenticated users
                        .requestMatchers("/user/profile").authenticated()
                        
                        // Require authentication for all other requests
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/products", true)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/error/403")
                )
                .csrf(csrf -> csrf.disable()) // Disable CSRF for development (enable in production)
                .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable()));
        
        return http.build();
    }
}
