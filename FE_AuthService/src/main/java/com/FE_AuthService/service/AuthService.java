package com.FE_AuthService.service;

import com.FE_AuthService.dto.AuthResponse;
import com.FE_AuthService.dto.LoginRequest;
import com.FE_AuthService.dto.SignupRequest;
import org.springframework.stereotype.Service;

@Service
public interface AuthService {
    public AuthResponse login(LoginRequest request);
    public AuthResponse signUp(SignupRequest request);

}
