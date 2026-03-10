package com.FE_AuthService.serviceIMPL;

import com.FE_AuthService.client.UserClient;
import com.FE_AuthService.dto.*;
import com.FE_AuthService.service.AuthService;
import com.FE_AuthService.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class AuthServiceIMPL implements AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthServiceIMPL.class);

    @Autowired private final UserClient userClient;
    @Autowired private final JwtService jwtService;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public AuthResponse signUp(SignupRequest request) {
        MDC.put("username", request.getUsername());
        MDC.put("email", request.getEmail());
        MDC.put("flow", "SIGNUP");
        long start = System.currentTimeMillis();
        try {
            logger.info("Signup flow started | username={} email={}", request.getUsername(), request.getEmail());

            LoginResponse existingUser = userClient.getUserByEmail(request.getEmail());
            if (existingUser != null) {
                logger.warn("Signup aborted — email already in use | email={}", request.getEmail());
                return new AuthResponse("Email already in use", null);
            }

            String encodedPassword = passwordEncoder.encode(request.getPassword());

            CreateUserRequest createUserRequest = new CreateUserRequest(
                    request.getUsername(),
                    request.getEmail(),
                    encodedPassword,
                    request.getRoles()
            );

            UserResponse createdUser = userClient.createUser(createUserRequest);
            logger.info("User created in UserService | userId={} username={}", createdUser.getId(), createdUser.getUsername());

            String token = jwtService.generateToken(
                    createdUser.getUsername(),
                    new ArrayList<>(request.getRoles())  // ✅ roles passed in
            );

            logger.info("Signup completed | username={} email={} duration={}ms",
                    request.getUsername(), request.getEmail(), System.currentTimeMillis() - start);

            return new AuthResponse("User created successfully", token);

        } catch (Exception e) {
            logger.error("Signup failed | username={} email={} error={} duration={}ms",
                    request.getUsername(), request.getEmail(), e.getMessage(), System.currentTimeMillis() - start, e);
            throw e;
        } finally {
            MDC.clear();
        }
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        // Login is handled directly in AuthController via AuthenticationManager
        return null;
    }
}