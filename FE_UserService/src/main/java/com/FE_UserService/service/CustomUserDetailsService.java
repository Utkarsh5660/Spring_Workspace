package com.FE_UserService.service;


import com.FE_UserService.model.Role;
import com.FE_UserService.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;


@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserService userService;
    @Autowired
    private RoleRepository  roleRepository;
    // this method loads user by email ID and not username because email id is subject fmore uniqurness that just username
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        try {
            var user = userService.getUserByEmail(email);
            List<Role> roles = roleRepository.findRolesByUserID(user.getId());
            return User.builder()
                    .username(user.getEmail())
//                    .password(user.getPassword()) // Should already be BCrypt encoded from database
//                    .disabled(!user.getEnabled())
                    .authorities(Collections.singletonList(new SimpleGrantedAuthority("USER")))
                    .build();
        } catch (Exception e) {
            throw new UsernameNotFoundException("Error found");
        }
    }
}
