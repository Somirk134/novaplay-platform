package com.novaplay.bff.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * User-facing BFF entry point.
 */
@SpringBootApplication(scanBasePackages = "com.novaplay")
public class NovaPlayBffWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(NovaPlayBffWebApplication.class, args);
    }
}
