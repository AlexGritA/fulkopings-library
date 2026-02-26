package se.example.fulkopingslibrary.model;

import jakarta.persistence.*;

@Entity
@Table(name = "book") // Tabell för böcker
public class Book extends Media {

    @Column(nullable = false)
    private String author;

    @Column(length = 13)
    private String isbn;

    public Book() {}

    public Book(String title, boolean available, String author, String isbn, MediaType mediaType) {
        super(title);
        this.setAvailable(available);
        this.author = author;
        this.isbn = isbn;
        this.setMediaType(mediaType);
    }

    // Getters och setters
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
}