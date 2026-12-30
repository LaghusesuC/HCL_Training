package com.hcl.day33;

import com.hcl.day33.entity.Author;
import com.hcl.day33.entity.Book;
import com.hcl.day33.repository.AuthorRepository;
import com.hcl.day33.repository.BookRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

@SpringBootApplication
public class Day33Application {

    public static void main(String[] args) {
        SpringApplication.run(Day33Application.class, args);
    }

    @Bean
    CommandLineRunner seedAndDemoVersionLock(AuthorRepository authorRepo, BookRepository bookRepo) {
        return args -> {
            Author martin = new Author("Robert Martin");
            martin.addBook(new Book("Clean Code", 3));
            martin.addBook(new Book("Clean Architecture", 2));

            Author bloch = new Author("Joshua Bloch");
            bloch.addBook(new Book("Effective Java", 4));

            authorRepo.save(martin);
            authorRepo.save(bloch);

            // Optimistic locking (@Version) conflict demonstration
            Book tx1 = bookRepo.findById(1L).orElseThrow();
            Book tx2 = bookRepo.findById(1L).orElseThrow(); // same version = 0

            tx1.setAvailableCopies(tx1.getAvailableCopies() - 1);
            bookRepo.saveAndFlush(tx1); // succeeds -> version becomes 1

            try {
                tx2.setAvailableCopies(tx2.getAvailableCopies() - 1);
                bookRepo.saveAndFlush(tx2); // stale version = 0 -> throws!
            } catch (ObjectOptimisticLockingFailureException ex) {
                System.out.println("[Optimistic Lock Demo] Caught conflict as expected: "
                        + ex.getClass().getSimpleName());
            }
        };
    }
}
