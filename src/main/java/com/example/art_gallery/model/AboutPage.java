package com.example.art_gallery.model;

import jakarta.persistence.*;

// The About page. There is only ever one, stored with id 1.
@Entity
@Table(name = "about_page")
public class AboutPage {
    public static final int ID = 1;

    // Always 1, so saving again changes the same page instead of adding another
    @Id
    private int id = ID;

    // Paragraphs are separated by a blank line
    @Column(name = "page_text", length = 5000) // same limit as AboutPageDTO
    private String text = "";

    @Column(length = 500)
    private String photoUrl = "";

    public int getId() { return id; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
}
