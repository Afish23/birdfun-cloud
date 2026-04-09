package com.birdfun;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * @author Afish
 * @date 2025/5/4 11:53
 */
@SpringBootApplication(scanBasePackages = {"com.birdfun"}, exclude = {DataSourceAutoConfiguration.class})
@EnableFeignClients
public class BirdFunCloudResourceRunApplication {
    public static void main(String[] args) {
        SpringApplication.run(BirdFunCloudResourceRunApplication.class, args);
    }
}
