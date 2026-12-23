package com.hcl.day31;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(
        title = "Books API",
        version = "1.0.0",
        description = "Day 31: Books REST API documented with OpenAPI 3.0 / Swagger UI",
        contact = @Contact(name = "HCL Training", email = "training@hcl.com")
))
public class Day31Application {
    public static void main(String[] args) {
        SpringApplication.run(Day31Application.class, args);
    }
}
