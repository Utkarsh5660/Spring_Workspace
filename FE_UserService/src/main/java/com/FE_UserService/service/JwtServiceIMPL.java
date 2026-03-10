package com.FE_UserService.service;

import com.FE_UserService.util.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class JwtServiceIMPL implements JwtService{

    @Autowired
    private JwtUtils jwtUtils;

//    @Override
//    public String generateToken(User user) {
//        return jwtUtils.generateToken(user.getUsername());
//    }

    @Override
    public boolean validateToken(String token, UserDetails userDetails) {
        return jwtUtils.validateToken(token, userDetails.getUsername());
    }

    @Override
    public String extractUsername(String token) {
        return "";
    }
}
