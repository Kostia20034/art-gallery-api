package com.example.art_gallery.repository;

import com.example.art_gallery.model.Artwork;
import com.example.art_gallery.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

// Reads and saves artworks in the database. Spring supplies the usual actions
// (find, save, delete) and builds the ones below from their names alone.
@Repository
public interface ArtworkRepository extends JpaRepository<Artwork, Integer> {
    // One category, a page at a time
    Page<Artwork> findByCategory(Category category, Pageable pageable);

    // Only the pieces marked as featured
    List<Artwork> findByFeaturedTrue();

    // One category, all at once, in the order asked for
    List<Artwork> findByCategory(Category category, Sort sort);
}
