package com.FE_UserService.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class UserResponse {
    private String id;
    private String username;
    private String email;
    private String password;
    private Set<String> roles;
}