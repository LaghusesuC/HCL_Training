package com.hcl.day33.service;

import com.hcl.day33.entity.Author;
import com.hcl.day33.entity.Book;
import com.hcl.day33.repository.AuthorRepository;
import com.hcl.day33.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LibraryService {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;

    public LibraryService(AuthorRepository authorRepository, BookRepository bookRepository) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public List<Author> getAllAuthorsWithBooks() {
        return authorRepository.findAllWithBooks(); // Single JOIN FETCH query (no N+1)
    }

    @Transactional(readOnly = true)
    public Page<Book> getBooksPaged(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    // Rolls back automatically on RuntimeException
    @Transactional
    public Book borrowBook(Long bookId, boolean simulateFailure) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + bookId));

        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No copies available for: " + book.getTitle());
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        Book updated = bookRepository.saveAndFlush(book);

        if (simulateFailure) {
            // Triggers automatic transaction rollback so availableCopies is restored
            throw new RuntimeException("Simulated failure after debiting copy -> rolling back!");
        }
        return updated;
    }
}
