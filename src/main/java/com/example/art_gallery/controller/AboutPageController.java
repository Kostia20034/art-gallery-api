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

@RestController
@RequestMapping("/api/v1/about")
public class AboutPageController {
    private final AboutPageService service;

    public AboutPageController(AboutPageService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<AboutPageDTO> getAboutPage() {
        return ResponseEntity.ok(service.get());
    }

    @PutMapping
    public ResponseEntity<AboutPageDTO> saveAboutPage(@Valid @RequestBody AboutPageDTO payload) {
        return ResponseEntity.ok(service.save(payload));
    }
}
