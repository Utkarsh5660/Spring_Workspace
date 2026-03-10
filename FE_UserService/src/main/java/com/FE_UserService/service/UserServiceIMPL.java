package com.FE_UserService.service;

import com.FE_UserService.dto.UserProfileUpdateRequest;
import com.FE_UserService.dto.UserResponse;
import com.FE_UserService.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class UserServiceIMPL implements UserService{

    private static final Logger logger = LoggerFactory.getLogger(UserServiceIMPL.class);

    @Autowired
//    @Qualifier("Jdbc")
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public User createUser(String username, String email, String password, Set<String> roleNames) {
        logger.info("Creating user with username: {} and email: {}", username, email);
        String emailSqlCheck = "Select count(*) from user_service.users where email =?";
        int count = jdbcTemplate.queryForObject(emailSqlCheck, Integer.class, email);
        if(count >0) throw new RuntimeException("Email already exists");
        String UUID = generateUniqueId().toString();
        LocalDateTime now = LocalDateTime.now();
        String encodedPassword = passwordEncoder.encode(password);

        String sql = "INSERT INTO user_service.users (" +
                "id, " +
                "username, " +
                "email, " +
                "password, " +
                "enabled, " +
                "created_at, " +
                "updated_at" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                UUID,
                username,
                email,
                password,
                true,
                Timestamp.valueOf(now),
                Timestamp.valueOf(now)
        );
        for (String roleName:roleNames){
            String roleId = jdbcTemplate.queryForObject(
                    "Select id from user_service.roles where name =?",
                    String.class,
                    roleName
            );
            if (roleId == null) {
                throw new RuntimeException("Role not found: " + roleName);
            }

            jdbcTemplate.update(
                    "Insert into user_service.user_roles(user_id,role_id) Values (?,?)",
                    UUID,
                    roleId
            );
        }
        return new User(
                UUID, username, email, password, true, now, now
        );
    }

    @Override
    public UserResponse getUserById(String userID) {
        String sql = "SELECT id, username, email FROM user_service.users WHERE id = ?";
        List<UserResponse> results = jdbcTemplate.query(sql, USER_RESPONSE_MAPPER, userID);
        if (results.isEmpty()) {
            logger.warn("getUserById failed — no user found with id: {}", userID);
            return null;
        }
        UserResponse user = results.get(0);
        user.setRoles(getRolesForUser(userID));
        return user;
    }

    @Override
    public User getUserByUsername(String username) {
        String sql ="Select * from user_service.users where username = ?";
        logger.info("Something ...");
        try{
            return jdbcTemplate.queryForObject(sql,(rs, rowNum) ->
                    new User(
                            rs.getString("id"),
                            rs.getString("username"),
                            rs.getString("email"),
                            rs.getString("password"),
                            rs.getBoolean("enabled"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getTimestamp("updated_at").toLocalDateTime()
                            ), username);
        }catch (EmptyResultDataAccessException e){
            logger.error("User not found : {}", username);
            throw new UsernameNotFoundException("User not found : "+username);
        }
        catch (Exception e) {
            logger.error("DATABASSE error occured while searchig for username : {}", username);
            throw new RuntimeException(e);
        }
    }

    @Override
    public UserResponse getUserByEmail(String email) {
        String sql = "Select * from user_service.users where email = ?";
        logger.info("###############Here###############");
        try{
            User tempUser = jdbcTemplate.queryForObject(sql, (rs, rowNum) ->
                    new User(
                            rs.getString("id"),
                            rs.getString("username"),
                            rs.getString("email"),
                            rs.getString("password"),
                            rs.getBoolean("enabled"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getTimestamp("updated_at").toLocalDateTime()
                    ), email);

            logger.info("Extracted user Id- {}",tempUser.toString());
            logger.info("###############Here###############");
            return new UserResponse(
                    tempUser.getId(),
                    tempUser.getUsername(),
                    tempUser.getEmail(),
                    tempUser.getPassword(),
                    this.getUserRoles(tempUser.getId())
            );
        }catch (EmptyResultDataAccessException e){
            logger.error("User not found with email hence returning null: {}", email);
            return null;
        }
        catch (Exception e) {
            logger.error("DATABASE error occurred while searching for username with email hence returning null: {}", email);
            return null;
        }
    }

    @Override
    public User updateUserProfile(String userId, UserProfileUpdateRequest request) {
        return null;
    }

    private String generateUniqueId() {
        return UUID.randomUUID().toString();
    }

    @Override
    public void deleteUser(String email) {
        String sql = "SELECT id FROM user_service.users WHERE email = ?";
        List<String> results = jdbcTemplate.queryForList(sql, String.class, email);
        if (results.isEmpty()) {
            logger.warn("deleteUser failed — no user found with email: {}", email);
            return;
        }
        String userId = results.get(0);
        jdbcTemplate.update("DELETE FROM user_service.user_roles WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM user_service.users WHERE id = ?", userId);
    }

    private static final RowMapper<UserResponse> USER_RESPONSE_MAPPER = (rs, rowNum) -> {
        UserResponse user = new UserResponse();
        user.setId(rs.getString("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        return user;
    };

    @Override
    public List<UserResponse> getAllUsers() {
        String sql = "SELECT id, username, email, password FROM user_service.users";
        List<UserResponse> users = jdbcTemplate.query(sql, USER_RESPONSE_MAPPER);
        users.forEach(user -> user.setRoles(getRolesForUser(user.getId())));
        return users;
    }

    @Override
    public int assignRole(String email, String roleName) {
        String sqlForUserId = "SELECT id FROM user_service.users WHERE email = ?";
        String sqlForRoleId = "Select id from user_service.roles where name = ?";
        String assignRoles = "Insert into user_service.user_roles(user_id,role_id) Values (?,?)";

        String userId = jdbcTemplate.queryForObject(sqlForUserId, String.class, email);
        String roleId = jdbcTemplate.queryForObject(sqlForRoleId, String.class, roleName);

        return jdbcTemplate.update(assignRoles, userId, roleId);

    }

    private Set<String> getRolesForUser(String userId) {
        String sql = """
            SELECT r.name FROM user_service.user_roles ur
            JOIN user_service.roles r ON ur.role_id = r.id
            WHERE ur.user_id = ?
            """;
        return new HashSet<>(jdbcTemplate.queryForList(sql, String.class, userId));
    }

    @Override
    public Set<String> getUserRoles(String userId) {
        String sql = "Select r.name from user_service.roles r join user_service.user_roles ur on ur.role_id = r.id where ur.user_id = ?";
        logger.info("Executing script :{}",sql);
        logger.info("Parameter : userID {}",userId);
        Set<String> roles = new HashSet<>(jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("name"), userId));
        logger.info("Extracted roles :{}",roles);
        return roles;
//        return new HashSet<>(jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("name"),userId));
    }

    public void changePassword(String email, String newPassword) {
        String checkSql = "SELECT COUNT(*) FROM user_service.users WHERE email = ?";
        int count = jdbcTemplate.queryForObject(checkSql, Integer.class, email);
        if (count == 0) {
            logger.warn("changePassword failed — no user found with email: {}", email);
            return;
        }
        String hashedPassword = passwordEncoder.encode(newPassword);
        String updateSql = "UPDATE user_service.users SET password = ?, updated_at = ? WHERE email = ?";
        int res = jdbcTemplate.update(updateSql, hashedPassword, LocalDateTime.now(), email);
        logger.info("SQL executed : {}",updateSql);
        logger.info("Parameters : new password: {},Email : {}",newPassword,email);
        logger.info("SQL Update :{}",res);
        logger.info("Password changed successfully for email: {}", email);
    }
}
