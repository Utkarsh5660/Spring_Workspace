package com.FE_AuthService.client;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class FeignClientInterceptor implements RequestInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(FeignClientInterceptor.class);
    private static final String INTERNAL_SECRET_HEADER = "X-Internal-Secret";
    @Value("${internal.api.secret}")
    private String internalSecret;

    @Override
    public void apply(RequestTemplate requestTemplate) {
        logger.info(">>> FeignInterceptor firing — attaching internal secret");
        requestTemplate.query("secretKey", "my-super-secret-internal-key-2024");
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String authHeader = request.getHeader("Authorization");
            logger.info(">>> Auth header being forwarded: {}", authHeader); // add this
            if (authHeader != null) {
                requestTemplate.header("Authorization", authHeader); // forward the token
            }
        }

    }
}
