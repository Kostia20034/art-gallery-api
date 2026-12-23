package com.example.art_gallery.service;

import com.example.art_gallery.dto.AboutPageDTO;
import com.example.art_gallery.model.AboutPage;
import com.example.art_gallery.repository.AboutPageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Reads and saves the About page
@Service
public class AboutPageService {
    private final AboutPageRepository repository;

    public AboutPageService(AboutPageRepository repository) {
        this.repository = repository;
    }

    // An About page that was never saved is simply empty
    public AboutPageDTO get() {
        AboutPage page = repository.findById(AboutPage.ID).orElseGet(AboutPage::new);
        return toDTO(page);
    }

    // Replaces the text and photo. strip() removes stray spaces at the start and end.
    @Transactional
    public AboutPageDTO save(AboutPageDTO payload) {
        AboutPage page = repository.findById(AboutPage.ID).orElseGet(AboutPage::new);
        page.setText(payload.getText().strip());
        page.setPhotoUrl(payload.getPhotoUrl().strip());
        return toDTO(repository.save(page));
    }

    // From the database version to the version the website receives
    private AboutPageDTO toDTO(AboutPage page) {
        return new AboutPageDTO(page.getText(), page.getPhotoUrl());
    }
}
