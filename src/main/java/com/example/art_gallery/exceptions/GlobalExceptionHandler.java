package com.example.art_gallery.exceptions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Map;
import java.util.stream.Collectors;

// One place that turns problems anywhere in the program into a clear answer for
// the website, with the standard code for each kind of problem.
@ControllerAdvice
public class GlobalExceptionHandler {

    // 404: the artwork does not exist
    @ExceptionHandler(ArtworkNotFoundException.class)
    public ResponseEntity<String> handleNotFound(ArtworkNotFoundException ex) {
        return ResponseEntity.status(404).body(ex.getMessage());
    }

    // 401: wrong email or password
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleInvalidCredentials(InvalidCredentialsException ex) {
        return ResponseEntity.status(401).body(Map.of("message", ex.getMessage()));
    }

    // 400: a form was filled in wrongly. All the reasons are joined into one message.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining(". "));
        return ResponseEntity.badRequest().body(Map.of("message", message));
    }
}
