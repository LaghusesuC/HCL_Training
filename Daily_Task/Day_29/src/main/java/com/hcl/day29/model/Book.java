package com.hcl.day29.model;

public class Book {
    private Long id;
    private Long authorId;
    private String title;
    private String author;
    private double price;

    public Book(Long id, Long authorId, String title, String author, double price) {
        this.id = id;
        this.authorId = authorId;
        this.title = title;
        this.author = author;
        this.price = price;
    }

    public Long getId() { return id; }
    public Long getAuthorId() { return authorId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public double getPrice() { return price; }

    public void setAuthorId(Long authorId) { this.authorId = authorId; }
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setPrice(double price) { this.price = price; }
}
