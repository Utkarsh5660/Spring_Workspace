package com.FE_UserService.service;

import com.FE_UserService.model.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public interface JwtService {
//    public String generateToken(User user);
    public boolean validateToken(String token , UserDetails userDetails);
    public String extractUsername(String token);
}
