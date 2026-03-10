package com.FE_AuthService.utils;



import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.UUID;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestId = UUID.randomUUID().toString();
        logger.info("FILTER HIT - uri={} authHeader={}",
                request.getRequestURI(),
                request.getHeader("Authorization"));

        long start = System.currentTimeMillis();

        try {
            logger.info("Incoming request | method={} uri={} ip={}",
                    request.getMethod(), request.getRequestURI(), request.getRemoteAddr());

            final String authorizationHeader = request.getHeader("Authorization");

            String username = null;
            String jwt = null;

            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                jwt = authorizationHeader.substring(7);
                logger.debug("Bearer token found | uri={}", request.getRequestURI());
                try {
                    username = jwtUtils.extractUsername(jwt);
                    request.setAttribute("email", username);
                    logger.info("DEBUG - setAttribute email: {}", username);
                    logger.debug("Username extracted from token | username={}", username);
                } catch (Exception e) {
                    logger.warn("Failed to extract username from JWT | uri={} error={}",
                            request.getRequestURI(), e.getMessage());
                    throw new RuntimeException(e);
                }
            } else {
                logger.debug("No Bearer token present | method={} uri={}",
                        request.getMethod(), request.getRequestURI());
            }

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                MDC.put("username", username);
                if (jwtUtils.validateToken(jwt, username)) {
                    UserDetails userDetails = new User(username, "", new ArrayList<>());
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    logger.info("Authentication set successfully | username={} uri={}",
                            username, request.getRequestURI());
                } else {
                    logger.warn("JWT token validation failed | username={} uri={}",
                            username, request.getRequestURI());
                }
            } else if (username != null) {
                logger.debug("Security context already has authentication | username={}", username);
            }

            filterChain.doFilter(request, response);

            logger.info("Request completed | method={} uri={} status={} duration={}ms",
                    request.getMethod(), request.getRequestURI(),
                    response.getStatus(), System.currentTimeMillis() - start);

        } catch (ServletException | IOException e) {
            logger.error("Filter chain error | method={} uri={} error={} duration={}ms",
                    request.getMethod(), request.getRequestURI(),
                    e.getMessage(), System.currentTimeMillis() - start, e);
            throw e;
        } finally {
            MDC.clear();
        }
    }
}