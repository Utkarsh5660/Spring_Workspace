package com.FE_UserService;

import org.springframework.boot.SpringApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class FridayEatsApplication {
    private static final Logger logger = LoggerFactory.getLogger(FridayEatsApplication.class);
	public static void main(String[] args) {
		SpringApplication.run(FridayEatsApplication.class, args);
        logger.info("Up and running");
	}
}