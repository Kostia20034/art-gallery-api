package com.example.art_gallery.exceptions;

// Raised when someone asks for an artwork that does not exist.
// GlobalExceptionHandler turns it into a "404 not found" answer.
public class ArtworkNotFoundException extends RuntimeException {
    public ArtworkNotFoundException(String message) {
        super(message);
    }
}
