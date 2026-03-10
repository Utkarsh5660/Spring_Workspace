package com.FE_UserService.controller;

import com.FE_UserService.dto.CreateUserRequest;
import com.FE_UserService.dto.UserResponse;
import com.FE_UserService.model.User;
import com.FE_UserService.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Value("${internal.api.secret}")
    private String secretInternal;

    @GetMapping("/testFunction")
    public String test() {
        logger.debug("Test endpoint invoked");
        return "test";
    }
    // Tested
    @PostMapping("/createUser")
    public ResponseEntity<UserResponse> createUser(
            @RequestBody CreateUserRequest request,
            @RequestParam(value = "secretKey", required = true) String key) {
        MDC.put("requestId", UUID.randomUUID().toString());
        MDC.put("email", request.getEmail());
        MDC.put("flow", "CREATE_USER");
        long start = System.currentTimeMillis();
        logger.info("####################################################");
        try {
            logger.info("Create user request received | username={} email={}",
                    request.getUsername(), request.getEmail());

            if (!key.equals(secretInternal)) {
                logger.warn("Create user rejected — invalid secret key | email={} duration={}ms",
                        request.getEmail(), System.currentTimeMillis() - start);
                return ResponseEntity.badRequest().body(new UserResponse());
            }

            User createdUser = userService.createUser(
                    request.getUsername(),
                    request.getEmail(),
                    request.getPassword(),
                    request.getRoles()
            );

            logger.info("User created successfully | userId={} username={} email={} duration={}ms",
                    createdUser.getId(), createdUser.getUsername(),
                    createdUser.getEmail(), System.currentTimeMillis() - start);

            return new ResponseEntity<>(new UserResponse(
                    createdUser.getId(),
                    createdUser.getUsername(),
                    createdUser.getEmail(),
                    createdUser.getPassword(),
                    request.getRoles()
            ), HttpStatus.CREATED);

        } catch (Exception e) {
            logger.error("Create user failed | email={} error={} duration={}ms",
                    request.getEmail(), e.getMessage(), System.currentTimeMillis() - start, e);
            throw e;
        } finally {
            MDC.clear();
        }
    }

    // Tested
    @PutMapping("/changePassword/{newPassword}")
    public ResponseEntity<UserResponse> changePassword(
            @PathVariable("newPassword") String password,
            HttpServletRequest request) {
        MDC.put("requestId", UUID.randomUUID().toString());
        MDC.put("flow", "CHANGE_PASSWORD");
        long start = System.currentTimeMillis();
        try {
            String email = (String) request.getAttribute("email");

            logger.info("Password change for email : {}",email);
            logger.info("Change password request received | email={}", email);

            userService.changePassword(email, password);
            logger.info("Password changed successfully | email={} duration={}ms",
                    email, System.currentTimeMillis() - start);
            return new ResponseEntity<>(new UserResponse(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Change password failed |  error={} duration={}ms",
                    e.getMessage(), System.currentTimeMillis() - start, e);
            throw e;
        } finally {
            MDC.clear();
        }
    }
    // Tested
    @DeleteMapping("/deleteUser/{email}")
    public ResponseEntity<UserResponse> deleteUser(@PathVariable String email) {
        MDC.put("requestId", UUID.randomUUID().toString());
        MDC.put("email", email);
        MDC.put("flow", "DELETE_USER");
        long start = System.currentTimeMillis();
        try {
            logger.info("Delete user request received | email={}", email);
            userService.deleteUser(email);
            logger.info("User deleted successfully | email={} duration={}ms",
                    email, System.currentTimeMillis() - start);
            return ResponseEntity.ok(new UserResponse());
        } catch (Exception e) {
            logger.error("Delete user failed | email={} error={} duration={}ms",
                    email, e.getMessage(), System.currentTimeMillis() - start, e);
            throw e;
        } finally {
            MDC.clear();
        }
    }

    // Tested
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/getAllUsers")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        MDC.put("requestId", UUID.randomUUID().toString());
        MDC.put("flow", "GET_ALL_USERS");
        long start = System.currentTimeMillis();
        try {
            logger.info("Get all users request received");
            List<UserResponse> users = userService.getAllUsers();
            logger.info("Fetched all users successfully | count={} duration={}ms",
                    users.size(), System.currentTimeMillis() - start);
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            logger.error("Get all users failed | error={} duration={}ms",
                    e.getMessage(), System.currentTimeMillis() - start, e);
            throw e;
        } finally {
            MDC.clear();
        }
    }

    // Tested
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/{email}/{role}")
    public ResponseEntity<String> assignRoles(
            @PathVariable("email") String email,
            @PathVariable("role") String role) {
        long start = System.currentTimeMillis();
        try {
            logger.info("Assign role request received | email={} role={}", email, role);
            userService.assignRole(email, role);
            logger.info("Role assigned successfully | email={} role={} duration={}ms",
                    email, role, System.currentTimeMillis() - start);
            return ResponseEntity.ok("Success");
        } catch (Exception e) {
            logger.error("Assign role failed | email={} role={} error={} duration={}ms",
                    email, role, e.getMessage(), System.currentTimeMillis() - start, e);
            throw e;
        } finally {
            MDC.clear();
        }
    }

    // Tested
    @GetMapping("/getUserByEmail")
    public ResponseEntity<UserResponse> getUserByEmail(
            @RequestParam("email") String email,
            @RequestParam(value = "secretKey", required = true) String key) {
        MDC.put("requestId", UUID.randomUUID().toString());
        MDC.put("email", email);
        MDC.put("flow", "GET_USER_BY_EMAIL");
        long start = System.currentTimeMillis();
        try {
            logger.info("Get user by email request received | email={}", email);

            if (!key.equals(secretInternal)) {
                logger.warn("Get user by email rejected — invalid secret key | email={} duration={}ms",
                        email, System.currentTimeMillis() - start);

                return ResponseEntity.badRequest().body(new UserResponse());
            }

            UserResponse user = userService.getUserByEmail(email);
            logger.info("User fetched successfully | email={} duration={}ms",
                    email, System.currentTimeMillis() - start);
            if(user!=null) logger.info(user.toString());
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            logger.error("Get user by email failed | email={} error={} duration={}ms",
                    email, e.getMessage(), System.currentTimeMillis() - start, e);
            throw e;
        } finally {
            MDC.clear();
        }
    }
}