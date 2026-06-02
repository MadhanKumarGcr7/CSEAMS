package com.cseams;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * CSEAMS - College Sports and Extracurricular Activities Management System
 * Main application entry point.
 */
@SpringBootApplication
@EnableScheduling
public class CseamsApplication {

    public static void main(String[] args) {
        SpringApplication.run(CseamsApplication.class, args);
    }
}
