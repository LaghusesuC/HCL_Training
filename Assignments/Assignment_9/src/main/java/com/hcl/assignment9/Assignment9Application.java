package com.hcl.assignment9;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class Assignment9Application {

    private static final Logger log = LoggerFactory.getLogger(Assignment9Application.class);

    public static void main(String[] args) {
        log.info("Starting Assignment 9 Logging & Monitoring service...");
        SpringApplication.run(Assignment9Application.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        log.info("Application startup completed successfully and is ready to accept requests.");
    }
}
