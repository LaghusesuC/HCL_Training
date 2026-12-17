package com.hcl.day25;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;

@Service("smsSender")
public class SmsNotificationSender implements NotificationSender {

    @PostConstruct
    public void init() {
        System.out.println("[Lifecycle] @PostConstruct -> SmsNotificationSender initialized");
    }

    @Override
    public void send(String recipient, String message) {
        System.out.println("[SMS]   To: " + recipient + " | Message: " + message);
    }

    @PreDestroy
    public void destroy() {
        System.out.println("[Lifecycle] @PreDestroy    -> SmsNotificationSender destroyed");
    }
}
