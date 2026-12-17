package com.hcl.day25;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Day25App {

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(NotificationConfig.class)) {

            System.out.println("\n=== 1. Constructor Injection (@Primary & @Qualifier) ===");
            NotificationService service = context.getBean(NotificationService.class);
            service.notifyAllChannels("aarav@hcl.com", "Welcome to Spring Core!");

            System.out.println("\n=== 2. Bean Scopes (Singleton vs Prototype) ===");
            var s1 = context.getBean(NotificationConfig.AuditTracker.class);
            var s2 = context.getBean(NotificationConfig.AuditTracker.class);
            System.out.println("Singleton AuditTracker  : s1=" + System.identityHashCode(s1)
                    + ", s2=" + System.identityHashCode(s2) + " (same? " + (s1 == s2) + ")");

            var p1 = context.getBean(NotificationConfig.NotificationSession.class);
            var p2 = context.getBean(NotificationConfig.NotificationSession.class);
            System.out.println("Prototype Session       : p1=" + System.identityHashCode(p1)
                    + ", p2=" + System.identityHashCode(p2) + " (same? " + (p1 == p2) + ")\n");
        }
        // context.close() triggers @PreDestroy on singleton beans
    }
}
