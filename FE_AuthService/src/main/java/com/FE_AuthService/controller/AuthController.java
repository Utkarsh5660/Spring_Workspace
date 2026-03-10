package com.FE_AuthService.controller;

import com.FE_AuthService.dto.AuthResponse;
import com.FE_AuthService.dto.LoginRequest;
import com.FE_AuthService.dto.SignupRequest;
import com.FE_AuthService.service.AuthService;
import com.FE_AuthService.utils.JwtUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/signUp")
    public ResponseEntity<AuthResponse> UserSignUp(@RequestBody SignupRequest request) {
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        MDC.put("username", request.getUsername());
        MDC.put("flow", "USER_SIGNUP");
        long start = System.currentTimeMillis();
        try {
            logger.info("Signup initiated | username={} email={}", request.getUsername(), request.getEmail());
            Set<String> roles = new HashSet<>();
            roles.add("ROLE_USER");
            request.setRoles(roles);
            AuthResponse response = authService.signUp(request);
            logger.info("Signup successful | username={} email={} duration={}ms",
                    request.getUsername(), request.getEmail(), System.currentTimeMillis() - start);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            logger.error("Signup failed | username={} email={} error={} duration={}ms",
                    request.getUsername(), request.getEmail(), e.getMessage(), System.currentTimeMillis() - start, e);
            throw e;
        } finally {
            MDC.clear();
        }
    }

    @PostMapping("/adminSignUp")
    public ResponseEntity<AuthResponse> AdminSignUp(@RequestBody SignupRequest request) {
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        MDC.put("username", request.getUsername());
        MDC.put("flow", "ADMIN_SIGNUP");
        long start = System.currentTimeMillis();
        try {
            logger.info("Admin signup initiated | username={} email={}", request.getUsername(), request.getEmail());
            Set<String> roles = new HashSet<>();
            roles.add("ROLE_ADMIN");
            request.setRoles(roles);
            AuthResponse response = authService.signUp(request);
            logger.info("Admin signup successful | username={} email={} duration={}ms",
                    request.getUsername(), request.getEmail(), System.currentTimeMillis() - start);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            logger.error("Admin signup failed | username={} email={} error={} duration={}ms",
                    request.getUsername(), request.getEmail(), e.getMessage(), System.currentTimeMillis() - start, e);
            throw e;
        } finally {
            MDC.clear();
        }
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        MDC.put("email", request.getEmail());
        MDC.put("flow", "LOGIN");
        long start = System.currentTimeMillis();
        try {
            logger.info("Login initiated | email={}", request.getEmail());
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
            List<String> roles = authentication.getAuthorities().stream()
                    .map(a -> a.getAuthority())
                    .toList();

            String jwt = jwtUtils.generateToken(authentication.getName(), roles);
            logger.info("Login successful | email={} duration={}ms",
                    request.getEmail(), System.currentTimeMillis() - start);
            return ResponseEntity.ok(new AuthResponse("Login Successful", jwt));
        } catch (BadCredentialsException e) {
            logger.warn("Login failed — bad credentials | email={} duration={}ms",
                    request.getEmail(), System.currentTimeMillis() - start);
            throw e;
        } catch (Exception e) {
            logger.error("Login failed — unexpected error | email={} error={} duration={}ms",
                    request.getEmail(), e.getMessage(), System.currentTimeMillis() - start, e);
            throw e;
        } finally {
            MDC.clear();
        }
    }
}
