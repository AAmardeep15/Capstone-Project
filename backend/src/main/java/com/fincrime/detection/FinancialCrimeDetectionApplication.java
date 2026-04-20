package com.fincrime.detection;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Financial Crime Detection System - Main Application Entry Point
 * Monitors transactions and flags suspicious financial activities.
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
@OpenAPIDefinition(
    info = @Info(
        title = "Financial Crime Detection API",
        version = "1.0.0",
        description = "REST API for monitoring, detecting and reporting financial crimes and suspicious transactions.",
        contact = @Contact(name = "FinCrime Team", email = "admin@fincrime.com"),
        license = @License(name = "MIT License")
    )
)
public class FinancialCrimeDetectionApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinancialCrimeDetectionApplication.class, args);
        System.out.println("""
            ╔══════════════════════════════════════════════════╗
            ║   Financial Crime Detection System - STARTED     ║
            ║   Swagger UI: http://localhost:8080/api/swagger-ui.html  ║
            ╚══════════════════════════════════════════════════╝
            """);
    }
}
