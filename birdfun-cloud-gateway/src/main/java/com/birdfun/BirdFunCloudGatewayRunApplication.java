package com.birdfun;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author Afish
 * @date 2025/5/2 10:00
 */
@SpringBootApplication(scanBasePackages = {"com.birdfun"})
public class BirdFunCloudGatewayRunApplication {
    public static void main(String[] args) {
        SpringApplication.run(BirdFunCloudGatewayRunApplication.class, args);
    }
}
