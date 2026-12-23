package com.example.art_gallery.exceptions;

// Raised when a login fails. The message is always the same, so nobody can use
// it to find out which emails have an account.
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}
