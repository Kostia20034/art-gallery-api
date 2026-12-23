package com.example.art_gallery.dto;

import com.example.art_gallery.model.Category;
import jakarta.validation.constraints.*;

// What the admin's form sends when adding or editing an artwork. The rules above
// each field are checked automatically; if one fails, its message is shown to
// the admin. (DTO = "data transfer object": a form filled in and sent over.)
public class ArtworkRequestDTO {

    @NotBlank(message = "Title cannot be blank")
    @Size(min = 2, max = 100, message = "Title must be between 2 and 100 characters")
    private String title;

    @NotBlank(message = "Description cannot be blank")
    @Size(max = 1000, message = "Description too long")
    private String description;

    @NotBlank(message = "Image URL cannot be blank")
    private String imageUrl;

    @NotNull(message = "Category is required")
    private Category category;

    // Show this piece at the top of the home page?
    private boolean featured = false;

    // Getters and Setters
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
}
