package com.hcl.assignment6;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(
        title = "Student Records REST API",
        version = "1.0",
        description = "Assignment 6: Layered Spring Boot REST API with Validation, @ControllerAdvice, and OpenAPI"
))
public class Assignment6Application {
    public static void main(String[] args) {
        SpringApplication.run(Assignment6Application.class, args);
    }
}
