package com.example.art_gallery.controller;

import com.example.art_gallery.dto.ArtworkRequestDTO;
import com.example.art_gallery.dto.ArtworkResponseDTO;
import com.example.art_gallery.model.Category;
import org.springframework.data.domain.Page;
import com.example.art_gallery.service.ArtworkService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Handles every request about artworks. Anyone can look; only the admin can add,
// edit or delete (the access rules are in SecurityConfig). The work itself is
// done in ArtworkService.
@RestController
@RequestMapping("/api/v1/artworks")
@CrossOrigin(origins = "*")
public class ArtworkController {

    private final ArtworkService service;

    public ArtworkController(ArtworkService service) {
        this.service = service;
    }

    // One artwork, by its number
    @GetMapping("/{id}")
    public ResponseEntity<ArtworkResponseDTO> getArtwork(@PathVariable int id) {
        return ResponseEntity.ok(service.getArtworkById(id));
    }

    // One page of artworks at a time, for the admin list. Page numbers start at 0.
    @GetMapping
    public ResponseEntity<Page<ArtworkResponseDTO>> getArtworkPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size) {
        return ResponseEntity.ok(service.getAllArtworks(page, size));
    }

    // Every artwork in one list, for the public gallery. The collection is small,
    // so it is not split into pages. The paged endpoints stay for the admin list.
    @GetMapping("/all")
    public ResponseEntity<List<ArtworkResponseDTO>> getEveryArtwork(
            @RequestParam(required = false) Category category) {
        return ResponseEntity.ok(service.getAllArtworksUnpaged(category));
    }

    // One page of artworks from a single category, such as PORTRAIT
    @GetMapping("/category/{category}")
    public ResponseEntity<Page<ArtworkResponseDTO>> getCategoryArtworks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size,
            @PathVariable Category category) {
        return ResponseEntity.ok(service.getArtworksByCategory(page, size, category));
    }

    // The pieces the admin marked as featured, for the top of the home page
    @GetMapping("/featured")
    public ResponseEntity<List<ArtworkResponseDTO>> getFeaturedArtworks() {
        return ResponseEntity.ok(service.getFeaturedArtworks());
    }

    // Add an artwork. @Valid checks the form first, e.g. that the title is not empty.
    @PostMapping
    public ResponseEntity<ArtworkResponseDTO> createArtwork(@Valid @RequestBody ArtworkRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createArtwork(request));
    }

    // Change an existing artwork
    @PutMapping("/{id}")
    public ResponseEntity<ArtworkResponseDTO> updateArtwork(
            @PathVariable int id,
            @Valid @RequestBody ArtworkRequestDTO request) {
        return ResponseEntity.ok(service.updateArtwork(id, request));
    }

    // Remove an artwork. "No content" means it worked and there is nothing to send back.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteArtwork(@PathVariable int id) {
        service.deleteArtwork(id);
        return ResponseEntity.noContent().build();
    }
}
