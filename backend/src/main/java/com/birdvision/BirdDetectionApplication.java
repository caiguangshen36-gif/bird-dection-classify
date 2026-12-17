package com.birdvision;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class BirdDetectionApplication {

    public static void main(String[] args) {
        SpringApplication.run(BirdDetectionApplication.class, args);
    }
}
