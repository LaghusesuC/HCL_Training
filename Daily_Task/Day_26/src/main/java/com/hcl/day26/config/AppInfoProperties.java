package com.hcl.day26.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.info")
public record AppInfoProperties(
        String name,
        String environment,
        String supportEmail
) {
}
