package com.hcl.day29.dto;

public record BookPatchRequest(Long authorId, String title, String author, Double price) {
}
