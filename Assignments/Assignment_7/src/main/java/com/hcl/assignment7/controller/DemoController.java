package com.hcl.assignment7.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class DemoController {

    @GetMapping("/public/health")
    public Map<String, String> publicHealth() {
        return Map.of("status", "UP", "access", "PUBLIC");
    }

    @GetMapping("/student/profile")
    public Map<String, String> studentProfile(Authentication auth) {
        return Map.of("user", auth.getName(), "area", "STUDENT_PORTAL");
    }

    @GetMapping("/admin/dashboard")
    public Map<String, String> adminDashboard(Authentication auth) {
        return Map.of("user", auth.getName(), "area", "ADMIN_DASHBOARD");
    }
}
