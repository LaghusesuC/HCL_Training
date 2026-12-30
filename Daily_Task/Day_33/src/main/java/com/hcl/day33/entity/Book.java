package com.hcl.day33.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private int availableCopies;

    // Optimistic locking column managed automatically by JPA
    @Version
    private Long version;

    // Owning side holds the foreign key column author_id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    @JsonIgnoreProperties("books")
    private Author author;

    protected Book() {}

    public Book(String title, int availableCopies) {
        this.title = title;
        this.availableCopies = availableCopies;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public int getAvailableCopies() { return availableCopies; }
    public Long getVersion() { return version; }
    public Author getAuthor() { return author; }

    public void setAuthor(Author author) { this.author = author; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }
}
