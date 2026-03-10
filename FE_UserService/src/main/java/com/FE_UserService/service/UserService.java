package com.FE_UserService.service;

import com.FE_UserService.dto.UserProfileUpdateRequest;
import com.FE_UserService.dto.UserResponse;
import com.FE_UserService.model.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public interface UserService {
    public User createUser(String username, String email, String password, Set<String> roleNames);
    public UserResponse getUserById(String userID);
    public User getUserByUsername(String username);
    public UserResponse getUserByEmail(String email);
    public User updateUserProfile(String userId, UserProfileUpdateRequest request);
    public void deleteUser(String email) ;
    public List<UserResponse> getAllUsers();
    public int assignRole(String userId, String roleName);
    public Set<String> getUserRoles(String  userId);
    public void changePassword(String email, String newPassword);
}
