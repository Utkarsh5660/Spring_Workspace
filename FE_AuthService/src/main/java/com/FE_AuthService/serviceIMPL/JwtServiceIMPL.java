package com.FE_AuthService.serviceIMPL;

import com.FE_AuthService.service.JwtService;
import com.FE_AuthService.utils.JwtUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JwtServiceIMPL implements JwtService {

    private static final Logger logger = LoggerFactory.getLogger(JwtServiceIMPL.class);

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public String generateToken(String username, List<String> roles) {
        long start = System.currentTimeMillis();
        try {
            logger.info("Generating JWT token | username={}", username);
            String token = jwtUtils.generateToken(username, roles);
            logger.info("JWT token generated successfully | username={} duration={}ms",
                    username, System.currentTimeMillis() - start);
            return token;
        } catch (Exception e) {
            logger.error("JWT token generation failed | username={} error={} duration={}ms",
                    username, e.getMessage(), System.currentTimeMillis() - start, e);
            throw e;
        }
    }

    @Override
    public boolean validateToken(String token, UserDetails userDetails) {
        long start = System.currentTimeMillis();
        try {
            logger.info("Validating JWT token | username={}", userDetails.getUsername());
            boolean isValid = jwtUtils.validateToken(token, userDetails.getUsername());
            if (isValid) {
                logger.info("JWT token is valid | username={} duration={}ms",
                        userDetails.getUsername(), System.currentTimeMillis() - start);
            } else {
                logger.warn("JWT token is invalid or expired | username={} duration={}ms",
                        userDetails.getUsername(), System.currentTimeMillis() - start);
            }
            return isValid;
        } catch (Exception e) {
            logger.error("JWT token validation failed | username={} error={} duration={}ms",
                    userDetails.getUsername(), e.getMessage(), System.currentTimeMillis() - start, e);
            throw e;
        }
    }
}