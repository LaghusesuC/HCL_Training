package com.hcl.day32.controller;

import com.hcl.day32.entity.Book;
import com.hcl.day32.repository.BookRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final BookRepository repository;

    public BookController(BookRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Book> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> getById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public List<Book> searchByAuthor(@RequestParam String author) {
        return repository.findByAuthorContainingIgnoreCase(author);
    }

    @GetMapping("/max-price")
    public List<Book> findByMaxPrice(@RequestParam BigDecimal price) {
        return repository.findBooksUpToPrice(price);
    }

    @GetMapping("/search-title")
    public List<Book> searchByTitle(@RequestParam String q) {
        return repository.searchByTitleNative(q);
    }

    @PostMapping
    public Book create(@RequestBody Book book) {
        return repository.save(book);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
