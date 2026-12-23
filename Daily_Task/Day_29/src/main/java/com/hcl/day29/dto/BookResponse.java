package com.hcl.day29.dto;

public record BookResponse(Long id, Long authorId, String title, String author, double price) {
}
