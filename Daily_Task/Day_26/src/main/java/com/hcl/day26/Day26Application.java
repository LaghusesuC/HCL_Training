package com.hcl.day26;

import com.hcl.day26.config.AppInfoProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppInfoProperties.class)
public class Day26Application {

    public static void main(String[] args) {
        SpringApplication.run(Day26Application.class, args);
    }
}
