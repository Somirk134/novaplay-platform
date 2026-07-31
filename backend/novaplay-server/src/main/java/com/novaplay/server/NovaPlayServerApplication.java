package com.novaplay.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * NovaPlay modular monolith application entry point.
 */
@SpringBootApplication(scanBasePackages = "com.novaplay")
public class NovaPlayServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(NovaPlayServerApplication.class, args);
    }
}
