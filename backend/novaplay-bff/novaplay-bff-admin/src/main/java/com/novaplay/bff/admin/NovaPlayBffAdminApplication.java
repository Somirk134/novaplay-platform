package com.novaplay.bff.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Admin BFF entry point.
 */
@SpringBootApplication(scanBasePackages = "com.novaplay")
public class NovaPlayBffAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(NovaPlayBffAdminApplication.class, args);
    }
}
