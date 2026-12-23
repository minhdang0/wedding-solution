package com.invitation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/** Điểm khởi động ứng dụng. Mọi package con của com.invitation đều được component-scan. */
@SpringBootApplication
@ConfigurationPropertiesScan
public class WeddingSolutionApplication {

    public static void main(String[] args) {
        SpringApplication.run(WeddingSolutionApplication.class, args);
    }
}
