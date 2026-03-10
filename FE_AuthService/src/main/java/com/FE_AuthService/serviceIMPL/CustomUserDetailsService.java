package com.FE_AuthService.serviceIMPL;



import com.FE_AuthService.client.UserClient;
import com.FE_AuthService.dto.LoginResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(CustomUserDetailsService.class);

    @Autowired
    private final UserClient userClient;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        MDC.put("email", email);
        MDC.put("flow", "LOAD_USER");
        long start = System.currentTimeMillis();
        try {
            logger.info("Loading user details | email={}", email);

            LoginResponse user = userClient.getUserByEmail(email);
            if (user == null) {
                logger.warn("User not found | email={} duration={}ms",
                        email, System.currentTimeMillis() - start);
                throw new UsernameNotFoundException("User not found with email: " + email);
            }

            logger.debug("User fetched from UserService | email={} roles={}", email, user.getRoles());

            UserDetails userDetails = User.builder()
                    .username(user.getEmail())
                    .password(user.getPassword())
                    .authorities(
                            user.getRoles()
                                    .stream()
                                    .map(SimpleGrantedAuthority::new)
                                    .collect(Collectors.toList())
                    )
                    .build();

            logger.info("User details loaded successfully | email={} roles={} duration={}ms",
                    email, user.getRoles(), System.currentTimeMillis() - start);

            return userDetails;

        } catch (UsernameNotFoundException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error while loading user | email={} error={} duration={}ms",
                    email, e.getMessage(), System.currentTimeMillis() - start, e);
            throw new UsernameNotFoundException("Error loading user with email: " + email, e);
        } finally {
            MDC.clear();
        }
    }
}
/*
Login flow:
User sends email + password
Spring calls loadUserByUsername
Auth Service calls User Service via Feign
User Service returns user + encoded password
Spring compares raw password with encoded password
If valid → generate JWT
 */