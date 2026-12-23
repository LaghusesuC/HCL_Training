package com.hcl.day29.dto;

public record BookRequest(Long authorId, String title, String author, double price) {
}
