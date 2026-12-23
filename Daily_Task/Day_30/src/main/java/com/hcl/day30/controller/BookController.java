package com.hcl.day30.controller;

import com.hcl.day30.dto.BookRequest;
import com.hcl.day30.dto.BookResponse;
import com.hcl.day30.exception.BookNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final Map<Long, BookResponse> store = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(1);

    public BookController() {
        long id = idSeq.getAndIncrement();
        store.put(id, new BookResponse(id, "Clean Code", "Robert Martin",
                "978-0132350884", 450.0, "info@publisher.com", LocalDate.now().plusMonths(1)));
    }

    @GetMapping
    public List<BookResponse> getAll() {
        return List.copyOf(store.values());
    }

    @GetMapping("/{id}")
    public BookResponse getById(@PathVariable Long id) {
        BookResponse book = store.get(id);
        if (book == null) {
            throw new BookNotFoundException(id);
        }
        return book;
    }

    @PostMapping
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest req) {
        long id = idSeq.getAndIncrement();
        BookResponse saved = new BookResponse(
                id, req.title(), req.author(), req.isbn(),
                req.price(), req.publisherEmail(), req.releaseDate()
        );
        store.put(id, saved);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.created(location).body(saved);
    }
}
