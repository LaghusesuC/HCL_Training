package com.hcl.day25;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

@Configuration
@ComponentScan("com.hcl.day25")
public class NotificationConfig {

    public static class AuditTracker {}

    public static class NotificationSession {}

    @Bean
    @Scope("singleton")
    public AuditTracker auditTracker() {
        return new AuditTracker();
    }

    @Bean
    @Scope("prototype")
    public NotificationSession notificationSession() {
        return new NotificationSession();
    }
}
