package se.example.fulkopingslibrary.model;

import jakarta.persistence.*;

@Entity
@Table(name = "other_media")
public class OtherMedia extends Media {

    @Column(nullable = false)
    private String description; // Beskrivning av media

    @ManyToOne
    @JoinColumn(name = "media_type_id", nullable = false)
    private MediaType mediaType;

    public OtherMedia() {}

    public OtherMedia(String title, String description, MediaType mediaType) {
        super(title); // title kommer från Media
        this.description = description;
        this.mediaType = mediaType;
    }

    // Getters och setters enligt vår struktur
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public MediaType getMediaType() { return mediaType; }
    public void setMediaType(MediaType mediaType) { this.mediaType = mediaType; }
}