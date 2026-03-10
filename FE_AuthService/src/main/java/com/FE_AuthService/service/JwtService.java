package com.FE_AuthService.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public interface JwtService {
    String generateToken(String username, List<String> roles);
    boolean validateToken(String token, UserDetails userDetails);
}