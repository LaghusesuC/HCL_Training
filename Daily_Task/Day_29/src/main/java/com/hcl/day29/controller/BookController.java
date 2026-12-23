package com.hcl.day29.controller;

import com.hcl.day29.dto.BookPatchRequest;
import com.hcl.day29.dto.BookRequest;
import com.hcl.day29.dto.BookResponse;
import com.hcl.day29.model.Book;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping(
        path = "/api/v1",
        produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
)
public class BookController {

    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(1);

    public BookController() {
        saveInitial(101L, "Clean Code", "Robert Martin", 450.0);
        saveInitial(101L, "Clean Architecture", "Robert Martin", 520.0);
        saveInitial(102L, "Effective Java", "Joshua Bloch", 550.0);
    }

    private void saveInitial(Long authorId, String title, String author, double price) {
        long id = idSeq.getAndIncrement();
        store.put(id, new Book(id, authorId, title, author, price));
    }

    // GET /api/v1/books (supports Accept: application/json or Accept: application/xml)
    @GetMapping("/books")
    public List<BookResponse> getAll() {
        return store.values().stream().map(this::toResponse).toList();
    }

    // GET /api/v1/books/{id}
    @GetMapping("/books/{id}")
    public ResponseEntity<BookResponse> getById(@PathVariable Long id) {
        Book book = store.get(id);
        return (book == null)
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(toResponse(book));
    }

    // Nested resource: GET /api/v1/authors/{authorId}/books
    @GetMapping("/authors/{authorId}/books")
    public List<BookResponse> getBooksByAuthor(@PathVariable Long authorId) {
        return store.values().stream()
                .filter(b -> authorId.equals(b.getAuthorId()))
                .map(this::toResponse)
                .toList();
    }

    // POST /api/v1/books
    @PostMapping(
            path = "/books",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public ResponseEntity<BookResponse> create(@RequestBody BookRequest request) {
        long id = idSeq.getAndIncrement();
        Book saved = new Book(id, request.authorId(), request.title(), request.author(), request.price());
        store.put(id, saved);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.created(location).body(toResponse(saved));
    }

    // PATCH /api/v1/books/{id} — partial update (only non-null fields updated)
    @PatchMapping(
            path = "/books/{id}",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public ResponseEntity<BookResponse> patch(@PathVariable Long id, @RequestBody BookPatchRequest request) {
        Book existing = store.get(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        if (request.authorId() != null) existing.setAuthorId(request.authorId());
        if (request.title() != null && !request.title().isBlank()) existing.setTitle(request.title());
        if (request.author() != null && !request.author().isBlank()) existing.setAuthor(request.author());
        if (request.price() != null) existing.setPrice(request.price());
        return ResponseEntity.ok(toResponse(existing));
    }

    // DELETE /api/v1/books/{id}
    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return (store.remove(id) == null)
                ? ResponseEntity.notFound().build()
                : ResponseEntity.noContent().build();
    }

    private BookResponse toResponse(Book b) {
        return new BookResponse(b.getId(), b.getAuthorId(), b.getTitle(), b.getAuthor(), b.getPrice());
    }
}
