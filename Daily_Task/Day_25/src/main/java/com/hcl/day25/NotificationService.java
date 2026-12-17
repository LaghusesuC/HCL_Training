package com.hcl.day25;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationSender primarySender; // @Primary -> EmailNotificationSender
    private final NotificationSender smsSender;     // @Qualifier("smsSender") -> SmsNotificationSender

    // Constructor injection (preferred: immutable final fields, easy to unit test)
    public NotificationService(
            NotificationSender primarySender,
            @Qualifier("smsSender") NotificationSender smsSender) {
        this.primarySender = primarySender;
        this.smsSender = smsSender;
    }

    public void notifyAllChannels(String recipient, String message) {
        primarySender.send(recipient, message);
        smsSender.send(recipient, message);
    }
}
