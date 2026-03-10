package com.FE_AuthService.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        logger.info("Initializing Security Filter Chain");
        try {
            http
                    .csrf(csrf -> {
                        csrf.disable();
                        logger.debug("CSRF disabled");
                    })
                    .cors(cors -> {
                        cors.configurationSource(corsConfigurationSource());
                        logger.debug("CORS configured");
                    })
                    .authorizeHttpRequests(auth -> {
                        auth.requestMatchers("/api/auth/**").permitAll()
                                .anyRequest().authenticated();
                        logger.debug("Authorization rules set | public=/api/auth/** | rest=authenticated");
                    })
                    .sessionManagement(session -> {
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
                        logger.debug("Session policy set | policy=STATELESS");
                    })
                    .addFilterBefore(jwtAuthenticationFilter,
                            UsernamePasswordAuthenticationFilter.class);

            logger.info("Security Filter Chain initialized successfully");
            return http.build();
        } catch (Exception e) {
            logger.error("Failed to initialize Security Filter Chain | error={}", e.getMessage(), e);
            throw e;
        }
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        logger.debug("Configuring CORS | allowedOrigins=* allowedMethods=GET,POST,PUT,DELETE,OPTIONS");
        try {
            CorsConfiguration config = new CorsConfiguration();
            config.setAllowedOriginPatterns(Arrays.asList("*"));
            config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
            config.setAllowedHeaders(Arrays.asList("*"));
            config.setAllowCredentials(true);

            UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
            source.registerCorsConfiguration("/**", config);

            logger.info("CORS configuration applied successfully");
            return source;
        } catch (Exception e) {
            logger.error("Failed to configure CORS | error={}", e.getMessage(), e);
            throw e;
        }
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        logger.debug("Initializing AuthenticationManager");
        try {
            AuthenticationManager manager = config.getAuthenticationManager();
            logger.info("AuthenticationManager initialized successfully");
            return manager;
        } catch (Exception e) {
            logger.error("Failed to initialize AuthenticationManager | error={}", e.getMessage(), e);
            throw e;
        }
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        logger.debug("Initializing PasswordEncoder | type=BCrypt");
        return new BCryptPasswordEncoder();
    }
}