package com.FE_AuthService.client;

import com.FE_AuthService.dto.CreateUserRequest;
import com.FE_AuthService.dto.LoginResponse;
import com.FE_AuthService.dto.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "user-service",url = "http://localhost:9091")
public interface UserClient {
    @GetMapping("/api/user/testFunction")
    String test();

    @PostMapping("/api/user/createUser")
    UserResponse createUser(@RequestBody CreateUserRequest user); // Configuration done

    @GetMapping("/api/user/getUserById/{id}")
    UserResponse getUserById(@PathVariable String id);

    @PutMapping("/api/user/changePassword/{id}/{newPassword}")
    UserResponse changePassword(@PathVariable("id") String id,
                                @PathVariable("newPassword")String password);

    @DeleteMapping("/api/user/deleteUser/{id}")
    UserResponse deleteUser(@PathVariable("id")String id);

    @GetMapping("/api/user/admin/{id}/{role}")
    List<UserResponse> getAllUsers();

    @PutMapping("/api/user/admin/{id}/{role}")
    String assignRoles(@PathVariable("id")String id,@PathVariable("role")String role);

    @GetMapping("/api/user/admin")
    String adminsonly();

    @GetMapping("/api/user/getUserByEmail")
    LoginResponse getUserByEmail(@RequestParam("email") String email); // Configuration done
}