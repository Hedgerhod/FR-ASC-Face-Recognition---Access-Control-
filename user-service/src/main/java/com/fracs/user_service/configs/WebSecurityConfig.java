package com.fracs.user_service.configs;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import com.fracs.user_service.services.UserDetailsServiceImpl;

@Configuration
@EnableMethodSecurity
public class WebSecurityConfig {
    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    /**
     * Named password encoder bean specific to gateway mode
     */
    @Bean(name = "gatewayPasswordEncoder")
    public PasswordEncoder gatewayPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Default password encoder that delegates to gatewayPasswordEncoder
     * This ensures services can autowire PasswordEncoder regardless of active
     * profile
     * Marked as @Primary so it's used for autowiring when multiple beans exist
     */
    @Bean
    @Primary
    public PasswordEncoder passwordEncoder() {
        return gatewayPasswordEncoder();
    }

    /**
     * Authentication provider bean needed for authentication manager
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Authentication manager bean needed for AuthenticationService
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Allow all requests - authentication handled by Gateway
                        .anyRequest().permitAll());

        // Add authentication provider to support login via AuthenticationManager
        http.authenticationProvider(authenticationProvider());

        return http.build();
    }
}