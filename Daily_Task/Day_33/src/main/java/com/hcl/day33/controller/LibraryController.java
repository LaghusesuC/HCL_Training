package com.hcl.day33.controller;

import com.hcl.day33.entity.Author;
import com.hcl.day33.entity.Book;
import com.hcl.day33.service.LibraryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class LibraryController {

    private final LibraryService service;

    public LibraryController(LibraryService service) {
        this.service = service;
    }

    // Fixed N+1 via JOIN FETCH
    @GetMapping("/authors")
    public List<Author> getAuthorsWithBooks() {
        return service.getAllAuthorsWithBooks();
    }

    // Paginated & sorted books: GET /api/v1/books?page=0&size=2&sort=title
    @GetMapping("/books")
    public Page<Book> getBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "2") int size,
            @RequestParam(defaultValue = "title") String sortBy) {
        return service.getBooksPaged(PageRequest.of(page, size, Sort.by(sortBy).ascending()));
    }

    // Transactional borrow with optional forced failure to verify rollback
    @PostMapping("/books/{id}/borrow")
    public ResponseEntity<Map<String, Object>> borrow(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean fail) {
        try {
            Book b = service.borrowBook(id, fail);
            return ResponseEntity.ok(Map.of(
                    "bookId", b.getId(),
                    "title", b.getTitle(),
                    "remainingCopies", b.getAvailableCopies(),
                    "version", b.getVersion()
            ));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }
}
