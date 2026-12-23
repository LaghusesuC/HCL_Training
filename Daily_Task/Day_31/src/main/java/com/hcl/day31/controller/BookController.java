package com.hcl.day31.controller;

import com.hcl.day31.dto.BookRequest;
import com.hcl.day31.dto.BookResponse;
import com.hcl.day31.exception.BookNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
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
@Tag(name = "Books", description = "CRUD operations for managing books")
public class BookController {

    private final Map<Long, BookResponse> store = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(1);

    public BookController() {
        long id = idSeq.getAndIncrement();
        store.put(id, new BookResponse(id, "Clean Code", "Robert Martin", 450.0));
    }

    @GetMapping
    @Operation(summary = "List all books", description = "Returns all books currently stored in memory.")
    @ApiResponse(responseCode = "200", description = "Books retrieved successfully")
    public List<BookResponse> getAll() {
        return List.copyOf(store.values());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a book by ID", description = "Finds a single book using its unique ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book found",
                    content = @Content(schema = @Schema(implementation = BookResponse.class))),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public BookResponse getById(
            @Parameter(description = "ID of the book", example = "1")
            @PathVariable Long id) {
        BookResponse book = store.get(id);
        if (book == null) {
            throw new BookNotFoundException(id);
        }
        return book;
    }

    @PostMapping
    @Operation(summary = "Create a new book", description = "Validates and stores a new book, returning 201 + Location.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book created",
                    content = @Content(schema = @Schema(implementation = BookResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest request) {
        long id = idSeq.getAndIncrement();
        BookResponse saved = new BookResponse(id, request.title(), request.author(), request.price());
        store.put(id, saved);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a book by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Book deleted"),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID of the book to delete", example = "1")
            @PathVariable Long id) {
        if (store.remove(id) == null) {
            throw new BookNotFoundException(id);
        }
        return ResponseEntity.noContent().build();
    }
}
