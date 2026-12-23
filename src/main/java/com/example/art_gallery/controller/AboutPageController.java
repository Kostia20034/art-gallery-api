package com.example.art_gallery.controller;

import com.example.art_gallery.dto.AboutPageDTO;
import com.example.art_gallery.service.AboutPageService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Handles requests for the About page: anyone can read it, only the admin can
// change it (the access rules are in SecurityConfig).
@RestController
@RequestMapping("/api/v1/about")
public class AboutPageController {
    private final AboutPageService service;

    public AboutPageController(AboutPageService service) {
        this.service = service;
    }

    // Read the About page
    @GetMapping
    public ResponseEntity<AboutPageDTO> getAboutPage() {
        return ResponseEntity.ok(service.get());
    }

    // Save the About page. @Valid checks the text and photo address first.
    @PutMapping
    public ResponseEntity<AboutPageDTO> saveAboutPage(@Valid @RequestBody AboutPageDTO payload) {
        return ResponseEntity.ok(service.save(payload));
    }
}
