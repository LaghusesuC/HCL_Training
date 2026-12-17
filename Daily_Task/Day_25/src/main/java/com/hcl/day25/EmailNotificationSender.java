package com.hcl.day25;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service("emailSender")
@Primary
public class EmailNotificationSender implements NotificationSender {

    @PostConstruct
    public void init() {
        System.out.println("[Lifecycle] @PostConstruct -> EmailNotificationSender initialized");
    }

    @Override
    public void send(String recipient, String message) {
        System.out.println("[EMAIL] To: " + recipient + " | Message: " + message);
    }

    @PreDestroy
    public void destroy() {
        System.out.println("[Lifecycle] @PreDestroy    -> EmailNotificationSender destroyed");
    }
}
