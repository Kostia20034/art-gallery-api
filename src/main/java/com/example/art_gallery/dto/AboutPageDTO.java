package com.example.art_gallery.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// What the About page shows; the same shape is read and saved
public class AboutPageDTO {

    @NotNull(message = "Text is missing")
    @Size(max = 5000, message = "Text must be 5000 characters or fewer")
    private String text;

    // Empty for no photo
    @NotNull(message = "Photo address is missing")
    @Size(max = 500, message = "Photo address is too long")
    @Pattern(regexp = "^(https://\\S+)?$", message = "Photo address must start with https://")
    private String photoUrl;

    public AboutPageDTO() {}

    public AboutPageDTO(String text, String photoUrl) {
        this.text = text;
        this.photoUrl = photoUrl;
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
}
