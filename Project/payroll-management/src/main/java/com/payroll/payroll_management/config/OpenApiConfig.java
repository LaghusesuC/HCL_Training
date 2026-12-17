package com.payroll.payroll_management.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI payrollOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Payroll Management System API")
                        .description(
                                "REST APIs for Employee and Payroll Management"
                        )
                        .version("v1"));
    }
}
