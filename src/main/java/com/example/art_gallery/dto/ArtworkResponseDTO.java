package com.example.art_gallery.dto;

import com.example.art_gallery.model.Category;
import java.time.LocalDateTime;

// What the website receives about an artwork. Kept separate from the database
// version (model/Artwork), so only what the site needs is ever sent out.
public class ArtworkResponseDTO {

    private int id;
    private String title;
    private String description;
    private String imageUrl;
    private Category category;
    private boolean featured;
    private LocalDateTime createdAt;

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
