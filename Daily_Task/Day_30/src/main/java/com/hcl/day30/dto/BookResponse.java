package com.hcl.day30.dto;

import java.time.LocalDate;

public record BookResponse(
        Long id,
        String title,
        String author,
        String isbn,
        double price,
        String publisherEmail,
        LocalDate releaseDate
) {}
