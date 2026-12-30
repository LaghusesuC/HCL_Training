package com.hcl.day37.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class BookController {

    @GetMapping("/public/ping")
    public Map<String, String> ping() {
        return Map.of("status", "OK", "access", "PUBLIC");
    }

    @GetMapping("/books")
    public List<Map<String, Object>> getBooks() {
        return List.of(
                Map.of("id", 1, "title", "Clean Code"),
                Map.of("id", 2, "title", "Effective Java")
        );
    }

    // Method-level security in addition to URL rule
    @PostMapping("/books")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> createBook(@RequestBody Map<String, String> body) {
        return Map.of("message", "Book created", "title", body.getOrDefault("title", "Untitled"));
    }

    @DeleteMapping("/books/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> deleteBook(@PathVariable Long id) {
        return Map.of("message", "Book deleted", "id", id);
    }
}
