package com.example.art_gallery.service;

import com.example.art_gallery.dto.ArtworkRequestDTO;
import com.example.art_gallery.dto.ArtworkResponseDTO;
import com.example.art_gallery.exceptions.ArtworkNotFoundException;
import com.example.art_gallery.model.Artwork;
import com.example.art_gallery.model.Category;
import com.example.art_gallery.repository.ArtworkRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;

// The work behind every artwork request: finding, adding, changing and deleting.
// Artworks are turned into an ArtworkResponseDTO before they leave this class.
@Service
public class ArtworkService {

    // id breaks ties, so pieces added at the same moment keep a stable order
    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));

    private final ArtworkRepository repo;

    public ArtworkService(ArtworkRepository repo) {
        this.repo = repo;
    }

    // One artwork, or a "not found" error
    public ArtworkResponseDTO getArtworkById(int id) {
        Artwork artwork = repo.findById(id).orElseThrow(() -> new ArtworkNotFoundException("ArtWork not found"));
        return toResponseDTO(artwork);
    }

    // One page of the collection, newest first
    public Page<ArtworkResponseDTO> getAllArtworks(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return repo.findAll(pageable).map(this::toResponseDTO);
    }

    // The whole collection in one query, newest first. Artworks have no linked
    // tables, so there are no extra queries per artwork.
    public List<ArtworkResponseDTO> getAllArtworksUnpaged(Category category) {
        List<Artwork> artworks = category == null
                ? repo.findAll(NEWEST_FIRST)
                : repo.findByCategory(category, NEWEST_FIRST);
        return artworks.stream().map(this::toResponseDTO).toList();
    }

    // The pieces marked as featured
    public List<ArtworkResponseDTO> getFeaturedArtworks() {
        return repo.findByFeaturedTrue()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    // One page of a single category, newest first
    public Page<ArtworkResponseDTO> getArtworksByCategory(int page, int size, Category category) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return repo.findByCategory(category, pageable).map(this::toResponseDTO);
    }

    // Adds a new artwork from the admin's form
    public ArtworkResponseDTO createArtwork(ArtworkRequestDTO dto) {
        Artwork artwork = new Artwork();
        artwork.setTitle(dto.getTitle());
        artwork.setDescription(dto.getDescription());
        artwork.setImageUrl(dto.getImageUrl());
        artwork.setCategory(dto.getCategory());
        artwork.setFeatured(dto.isFeatured());
        Artwork saved = repo.save(artwork);
        return toResponseDTO(saved);
    }

    // Replaces an existing artwork's details with those from the admin's form
    public ArtworkResponseDTO updateArtwork(int id, ArtworkRequestDTO dto) {
        Artwork existing = repo.findById(id)
                .orElseThrow(() -> new ArtworkNotFoundException("Artwork not found"));
        existing.setTitle(dto.getTitle());
        existing.setDescription(dto.getDescription());
        existing.setImageUrl(dto.getImageUrl());
        existing.setCategory(dto.getCategory());
        existing.setFeatured(dto.isFeatured());
        Artwork saved = repo.save(existing);
        return toResponseDTO(saved);
    }

    // Checks that the artwork exists first, so a wrong number gives a clear error
    public void deleteArtwork(int id) {
        repo.findById(id)
                .orElseThrow(() -> new ArtworkNotFoundException("Artwork not found"));
        repo.deleteById(id);
    }

    // From the database version to the version the website receives
    private ArtworkResponseDTO toResponseDTO(Artwork artwork) {
        ArtworkResponseDTO dto = new ArtworkResponseDTO();
        dto.setId(artwork.getId());
        dto.setTitle(artwork.getTitle());
        dto.setDescription(artwork.getDescription());
        dto.setImageUrl(artwork.getImageUrl());
        dto.setCategory(artwork.getCategory());
        dto.setFeatured(artwork.isFeatured());
        dto.setCreatedAt(artwork.getCreatedAt());
        return dto;
    }
}
