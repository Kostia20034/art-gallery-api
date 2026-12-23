package com.example.art_gallery.controller;

import com.example.art_gallery.model.User;
import com.example.art_gallery.repository.UserRepository;
import com.example.art_gallery.security.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Checks who may do what: the admin can add, edit and delete artworks; visitors
// and old accounts cannot, and nobody can sign up.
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

    @Autowired
    private UserRepository users;

    @Autowired
    private JwtUtil jwtUtil;

    // The admin account is created at startup from admin.email and admin.password
    private String logInAsAdmin() throws Exception {
        String body = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@example.com\",\"password\":\"test-only-password\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + objectMapper.readTree(body).get("token").asText();
    }

    // A visitor account left over from the old sign-up, with a valid token
    private String oldVisitorToken() {
        String email = "visitor@example.com";
        if (users.findByEmail(email).isEmpty()) {
            User user = new User();
            user.setEmail(email);
            user.setPassword("not-used");
            users.save(user);
        }
        return "Bearer " + jwtUtil.generateToken(email, "ROLE_USER");
    }

    @Test
    void adminCanAddEditAndDeleteWhatVisitorsSee() throws Exception {
        String admin = logInAsAdmin();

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
        String user = oldVisitorToken();

        mockMvc.perform(post(ARTWORKS).contentType(MediaType.APPLICATION_JSON).content(ARTWORK))
                .andExpect(status().isForbidden());
        mockMvc.perform(post(ARTWORKS).header("Authorization", user)
                        .contentType(MediaType.APPLICATION_JSON).content(ARTWORK))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/contact")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/contact").header("Authorization", user))
                .andExpect(status().isForbidden());
    }

    @Test
    void nobodyCanCreateAnAccount() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"new@example.com\",\"password\":\"long-enough\"}"))
                .andExpect(status().is4xxClientError());
        assertTrue(users.findByEmail("new@example.com").isEmpty());
    }
}
