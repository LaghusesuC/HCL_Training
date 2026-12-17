package com.hcl.day28.controller;

import com.hcl.day28.dto.BookRequest;
import com.hcl.day28.dto.BookResponse;
import com.hcl.day28.mapper.BookMapper;
import com.hcl.day28.model.Book;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(1);
    private final BookMapper mapper;

    public BookController(BookMapper mapper) {
        this.mapper = mapper;
        saveInitial("Clean Code", "Robert Martin", 450.0);
        saveInitial("Effective Java", "Joshua Bloch", 550.0);
    }

    private void saveInitial(String title, String author, double price) {
        long id = idSeq.getAndIncrement();
        store.put(id, new Book(id, title, author, price));
    }

    // GET /api/v1/books?author=...&title=...
    @GetMapping
    public List<BookResponse> getAll(
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String title) {
        return store.values().stream()
                .filter(b -> author == null || b.getAuthor().toLowerCase().contains(author.toLowerCase()))
                .filter(b -> title == null || b.getTitle().toLowerCase().contains(title.toLowerCase()))
                .map(mapper::toResponse)
                .toList();
    }

    // GET /api/v1/books/{id}
    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getById(@PathVariable Long id) {
        Book book = store.get(id);
        return (book == null)
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(mapper.toResponse(book));
    }

    // POST /api/v1/books -> 201 Created + Location header
    @PostMapping
    public ResponseEntity<BookResponse> create(@RequestBody BookRequest request) {
        long id = idSeq.getAndIncrement();
        Book saved = mapper.toEntity(id, request);
        store.put(id, saved);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.created(location).body(mapper.toResponse(saved));
    }

    // PUT /api/v1/books/{id}
    @PutMapping("/{id}")
    public ResponseEntity<BookResponse> update(@PathVariable Long id, @RequestBody BookRequest request) {
        Book existing = store.get(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        existing.setTitle(request.title());
        existing.setAuthor(request.author());
        existing.setPrice(request.price());
        return ResponseEntity.ok(mapper.toResponse(existing));
    }

    // DELETE /api/v1/books/{id} -> 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return (store.remove(id) == null)
                ? ResponseEntity.notFound().build()
                : ResponseEntity.noContent().build();
    }
}
