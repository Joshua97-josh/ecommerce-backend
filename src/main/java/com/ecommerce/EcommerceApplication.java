package com.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * EcommerceApplication — Entry point for the Spring Boot application.
 *
 * @SpringBootApplication enables:
 *   - @Configuration     (Spring configuration)
 *   - @EnableAutoConfiguration (auto-configures beans)
 *   - @ComponentScan     (scans com.ecommerce package)
 */
@SpringBootApplication
public class EcommerceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceApplication.class, args);
        System.out.println("\n✅ E-Commerce Backend started on http://localhost:8080\n");
    }
}
