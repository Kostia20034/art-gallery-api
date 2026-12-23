package com.example.art_gallery.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

// One artwork as stored in the database: each Artwork is a row in the "artworks"
// table, and each field below is a column.
@Entity
@Table(name = "artworks")
public class Artwork {

    // The database hands out the number: 1, 2, 3...
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank(message = "Title cannot be blank")
    @Size(min = 2, max = 100, message = "Title must be between 2 and 100 characters")
    private String title;

    @NotBlank(message = "Description cannot be blank")
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    // Where the picture is stored online; the picture itself is not in the database
    @NotBlank(message = "Image URL cannot be blank")
    private String imageUrl;

    // Saved as a word such as PORTRAIT, so the table stays readable
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Category is required")
    private Category category;

    private boolean featured = false;  // show on homepage?

    // When the piece was added. Set once, never changed.
    @Column(updatable = false)
    private LocalDateTime createdAt;

    // Runs by itself just before a new artwork is saved
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
