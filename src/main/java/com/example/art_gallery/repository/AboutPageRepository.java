package com.example.art_gallery.repository;

import com.example.art_gallery.model.AboutPage;
import org.springframework.data.jpa.repository.JpaRepository;

// Reads and saves the About page in the database. Spring writes the code for the
// usual actions (find, save, delete), so nothing else is needed here.
public interface AboutPageRepository extends JpaRepository<AboutPage, Integer> {
}
