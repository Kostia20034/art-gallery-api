package com.example.art_gallery.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ArtworkAccessTest {

    private static final String ARTWORKS = "/api/v1/artworks";
    private static final String ARTWORK = """
            {"title": "Rivers", "description": "A cat", "imageUrl": "https://example.com/a.jpg", "category": "ANIMALS"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String register(String email) throws Exception {
        String body = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"long-enough\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + objectMapper.readTree(body).get("token").asText();
    }

    @Test
    void adminCanAddEditAndDeleteWhatVisitorsSee() throws Exception {
        String admin = register("admin@example.com");

        String created = mockMvc.perform(post(ARTWORKS).header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(ARTWORK))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String url = ARTWORKS + "/" + objectMapper.readTree(created).get("id").asInt();

        mockMvc.perform(put(url).header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(ARTWORK.replace("Rivers", "Rivers II")))
                .andExpect(status().isOk());
        mockMvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Rivers II"));

        mockMvc.perform(delete(url).header("Authorization", admin)).andExpect(status().isNoContent());
        mockMvc.perform(get(url)).andExpect(status().isNotFound());
    }

    @Test
    void othersCannotChangeArtworksOrReadMessages() throws Exception {
        String user = register("visitor@example.com");

        mockMvc.perform(post(ARTWORKS).contentType(MediaType.APPLICATION_JSON).content(ARTWORK))
                .andExpect(status().isForbidden());
        mockMvc.perform(post(ARTWORKS).header("Authorization", user)
                        .contentType(MediaType.APPLICATION_JSON).content(ARTWORK))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/contact")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/contact").header("Authorization", user))
                .andExpect(status().isForbidden());
    }
}
