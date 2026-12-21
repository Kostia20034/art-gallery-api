package com.example.art_gallery.service;

import com.example.art_gallery.dto.AboutPageDTO;
import com.example.art_gallery.model.AboutPage;
import com.example.art_gallery.repository.AboutPageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public AboutPageDTO save(AboutPageDTO payload) {
        AboutPage page = repository.findById(AboutPage.ID).orElseGet(AboutPage::new);
        page.setText(payload.getText().strip());
        page.setPhotoUrl(payload.getPhotoUrl().strip());
        return toDTO(repository.save(page));
    }

    private AboutPageDTO toDTO(AboutPage page) {
        return new AboutPageDTO(page.getText(), page.getPhotoUrl());
    }
}
