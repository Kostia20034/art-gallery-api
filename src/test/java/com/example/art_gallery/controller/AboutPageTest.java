package com.example.art_gallery.controller;

import com.example.art_gallery.security.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Checks the About page: it starts empty, the admin can change it, nobody else can
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD) // each test starts with no About page
class AboutPageTest {

    private static final String ABOUT = "/api/v1/about";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtUtil jwtUtil;

    // Logs in with the test admin account and returns the token to send along
    private String logInAsAdmin() throws Exception {
        String body = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@example.com\",\"password\":\"test-only-password\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + objectMapper.readTree(body).get("token").asText();
    }

    // Tries to save the page. Without an authorization it is a visitor trying.
    private ResultActions save(String authorization, String text, String photoUrl) throws Exception {
        var request = put(ABOUT).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("text", text, "photoUrl", photoUrl)));
        if (authorization != null) request.header("Authorization", authorization);
        return mockMvc.perform(request);
    }

    @Test
    void anAboutPageThatWasNeverSavedIsEmpty() throws Exception {
        mockMvc.perform(get(ABOUT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value(""))
                .andExpect(jsonPath("$.photoUrl").value(""));
    }

    @Test
    void adminCanSaveTheAboutPageAndVisitorsSeeIt() throws Exception {
        String admin = logInAsAdmin();
        save(admin, "  I paint every day.\n\nI live by the sea.  ", "https://example.com/me.jpg")
                .andExpect(status().isOk());
        // Saving again changes the same page
        save(admin, "I paint every day.\n\nI live by the sea.", "").andExpect(status().isOk());

        mockMvc.perform(get(ABOUT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("I paint every day.\n\nI live by the sea."))
                .andExpect(jsonPath("$.photoUrl").value(""));
    }

    @Test
    void onlyTheAdminCanChangeTheAboutPage() throws Exception {
        save(null, "Hacked", "").andExpect(status().isForbidden());
        String visitor = "Bearer " + jwtUtil.generateToken("visitor@example.com", "ROLE_USER");
        save(visitor, "Hacked", "").andExpect(status().isForbidden());
        mockMvc.perform(get(ABOUT)).andExpect(jsonPath("$.text").value(""));
    }

    @Test
    void aRefusedSaveExplainsWhy() throws Exception {
        String admin = logInAsAdmin();
        save(admin, "a".repeat(5001), "")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Text must be 5000 characters or fewer"));
        save(admin, "Hello", "javascript:alert(1)")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Photo address must start with https://"));
        save(admin, "a".repeat(5000), "").andExpect(status().isOk());
    }
}
