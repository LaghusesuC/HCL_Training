package com.hcl.day33.repository;

import com.hcl.day33.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {
    // Inherits Page<Book> findAll(Pageable pageable) and List<Book> findAll(Sort sort)
}
