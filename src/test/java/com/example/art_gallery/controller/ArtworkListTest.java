package com.example.art_gallery.controller;

import com.example.art_gallery.model.Artwork;
import com.example.art_gallery.model.Category;
import com.example.art_gallery.repository.ArtworkRepository;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Checks the list behind the public gallery: complete, newest first, can be
// filtered, and quick to load however many artworks there are.
@SpringBootTest
@AutoConfigureMockMvc
class ArtworkListTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ArtworkRepository repo;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    // Each test starts with an empty collection
    @BeforeEach
    void setUp() {
        repo.deleteAll();
    }

    // Puts one made-up artwork in the test database
    private void add(String title, Category category) {
        Artwork artwork = new Artwork();
        artwork.setTitle(title);
        artwork.setDescription("A piece");
        artwork.setImageUrl("https://example.com/" + title + ".jpg");
        artwork.setCategory(category);
        repo.save(artwork);
    }

    @Test
    void listsEveryArtworkNewestFirstWithoutPages() throws Exception {
        for (int i = 1; i <= 18; i++) add("Piece " + i, Category.OTHER);

        mockMvc.perform(get("/api/v1/artworks/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(18)))
                .andExpect(jsonPath("$[0].title").value("Piece 18"))
                .andExpect(jsonPath("$[17].title").value("Piece 1"));
    }

    @Test
    void filtersByCategory() throws Exception {
        add("Billy", Category.PORTRAIT);
        add("Hills", Category.LANDSCAPE);
        add("Mina", Category.PORTRAIT);

        mockMvc.perform(get("/api/v1/artworks/all").param("category", "PORTRAIT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].title", contains("Mina", "Billy")));
    }

    @Test
    void usesOneDatabaseQueryHoweverManyArtworksThereAre() throws Exception {
        for (int i = 1; i <= 18; i++) add("Piece " + i, Category.ANIMALS);
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();
        try {
            mockMvc.perform(get("/api/v1/artworks/all")).andExpect(status().isOk());
            assertEquals(1, statistics.getPrepareStatementCount());
        } finally {
            statistics.setStatisticsEnabled(false);
        }
    }

    @Test
    void isPublic() throws Exception {
        mockMvc.perform(get("/api/v1/artworks/all")).andExpect(status().isOk());
    }
}
