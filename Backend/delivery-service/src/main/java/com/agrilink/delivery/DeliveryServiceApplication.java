package com.agrilink.delivery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class DeliveryServiceApplication {

    public static void main(String[] args) {
        if (System.getenv("DB_USERNAME") == null && System.getProperty("DB_USERNAME") == null) {
            System.setProperty("DB_USERNAME", "root");
        }
        if (System.getenv("DB_PASSWORD") == null && System.getProperty("DB_PASSWORD") == null) {
            System.setProperty("DB_PASSWORD", "");
        }
        SpringApplication.run(DeliveryServiceApplication.class, args);
    }

}

