package com.example.art_gallery.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// One message from the contact form, stored as a row in the "contacts" table
@Entity
@Table(name = "contacts")
public class Contact {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private String email;

    @Column(length = 1000) // same limit as ContactRequestDTO
    private String message;

    // When the message arrived. Set once, never changed.
    @Column(updatable = false)
    private LocalDateTime createdAt;

    // Runs by itself just before a new message is saved
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
