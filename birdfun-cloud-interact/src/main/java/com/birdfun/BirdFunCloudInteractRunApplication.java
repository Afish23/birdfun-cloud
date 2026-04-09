package com.birdfun;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author Afish
 * @date 2025/5/2 10:38
 */
@SpringBootApplication(scanBasePackages = {"com.birdfun"})
@MapperScan(basePackages = {"com.birdfun.mappers"})
@EnableFeignClients
@EnableScheduling
public class BirdFunCloudInteractRunApplication {
    public static void main(String[] args) {
        SpringApplication.run(BirdFunCloudInteractRunApplication.class, args);
    }
}
