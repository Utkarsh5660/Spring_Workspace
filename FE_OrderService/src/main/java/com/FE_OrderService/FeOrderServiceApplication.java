package com.FE_OrderService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = {UserDetailsServiceAutoConfiguration.class})
public class FeOrderServiceApplication {
    private static final Logger logger = LoggerFactory.getLogger(FeOrderServiceApplication.class);
	public static void main(String[] args) {
		SpringApplication.run(FeOrderServiceApplication.class, args);
        logger.info("Up and working sir");
	}

}
