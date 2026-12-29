package com.agrilink.cooperative;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.Map;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableScheduling
public class CooperativeManagementServiceApplication {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(CooperativeManagementServiceApplication.class);
        String eurekaUrl = System.getenv().getOrDefault(
                "EUREKA_CLIENT_SERVICEURL_DEFAULTZONE", "http://localhost:8761/eureka");
        app.setDefaultProperties(Map.of(
                "springdoc.api-docs.path", "/api/ms5/v3/api-docs",
                "springdoc.swagger-ui.path", "/api/ms5/swagger-ui.html",
                "eureka.client.service-url.defaultZone", eurekaUrl,
                "eureka.instance.prefer-ip-address", "true"
        ));
        app.run(args);
    }
}
