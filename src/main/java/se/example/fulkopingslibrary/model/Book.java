package se.example.fulkopingslibrary.model;

import jakarta.persistence.*;

@Entity
@Table(name = "book") // Tabell för böcker
public class Book extends Media {

    @Column(nullable = false)
    private String author;

    @Column(length = 13)
    private String isbn;

    @ManyToOne
    @JoinColumn(name = "media_type_id", nullable = false)
    private MediaType mediaType;

    public Book() {}

    public Book(String title, boolean available, String author, String isbn, MediaType mediaType) {
        super(title);
        this.setAvailable(available);
        this.author = author;
        this.isbn = isbn;
        this.mediaType = mediaType;
    }

    // Getters och setters
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public MediaType getMediaType() { return mediaType; }
    public void setMediaType(MediaType mediaType) { this.mediaType = mediaType; }
}