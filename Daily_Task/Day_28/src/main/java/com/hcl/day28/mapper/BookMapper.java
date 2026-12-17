package com.hcl.day28.mapper;

import com.hcl.day28.dto.BookRequest;
import com.hcl.day28.dto.BookResponse;
import com.hcl.day28.model.Book;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {

    public Book toEntity(Long id, BookRequest req) {
        return new Book(id, req.title(), req.author(), req.price());
    }

    public BookResponse toResponse(Book book) {
        return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(), book.getPrice());
    }
}
