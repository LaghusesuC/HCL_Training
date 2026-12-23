package com.hcl.day32.repository;

import com.hcl.day32.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    // 1. Derived query method (Spring generates SQL from the method name)
    List<Book> findByAuthorContainingIgnoreCase(String author);

    // 2. JPQL @Query (uses entity name 'Book' and field names)
    @Query("SELECT b FROM Book b WHERE b.price <= :maxPrice ORDER BY b.price ASC")
    List<Book> findBooksUpToPrice(@Param("maxPrice") BigDecimal maxPrice);

    // 3. Native SQL @Query (uses actual table name 'books')
    @Query(value = "SELECT * FROM books WHERE LOWER(title) LIKE LOWER(CONCAT('%', :keyword, '%'))",
            nativeQuery = true)
    List<Book> searchByTitleNative(@Param("keyword") String keyword);
}
