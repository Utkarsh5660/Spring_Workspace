package com.FE_AuthService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class FeAuthServiceApplication {
    private static final Logger logger = LoggerFactory.getLogger(FeAuthServiceApplication.class);
	public static void main(String[] args) {
		SpringApplication.run(FeAuthServiceApplication.class, args);
        logger.info("Up and running sir");
	}

}
