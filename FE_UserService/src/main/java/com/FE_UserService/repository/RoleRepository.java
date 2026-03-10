package com.FE_UserService.repository;

import com.FE_UserService.model.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class RoleRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public Role findByEmail(String email){
        String sql = "Select * from user_service.roles where email = ?";
        return jdbcTemplate.queryForObject(
                sql,
                new Object[]{email},
                (rs, rowNum) -> new Role (
                        rs.getString("id"),
                        rs.getString("name")
                )
        );
    }
    public List<Role> findRolesByUserID(String userId){
        String sql = "SELECT r.id, r.name " +
                "FROM user_service.roles r " +
                "JOIN user_service.user_roles ur ON r.id = ur.role_id " +
                "WHERE ur.user_id = ?";
        return jdbcTemplate.query(
                sql,
                new Object[]{userId},
                (rs, rowNum) -> new Role(
                        rs.getString("id"),
                        rs.getString("name")
                )
        );
    }
}
