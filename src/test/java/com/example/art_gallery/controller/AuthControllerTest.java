package com.example.art_gallery.controller;

import com.example.art_gallery.exceptions.GlobalExceptionHandler;
import com.example.art_gallery.model.User;
import com.example.art_gallery.repository.UserRepository;
import com.example.art_gallery.security.JwtUtil;
import com.example.art_gallery.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Uses a fake repository, so it needs no database
class AuthControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
        User user = new User();
        user.setEmail("mina@example.com");
        user.setPassword(encoder.encode("correct-password"));

        UserRepository users = mock(UserRepository.class);
        when(users.findByEmail("mina@example.com")).thenReturn(Optional.of(user));

        AuthService service = new AuthService(users, encoder, mock(JwtUtil.class));
        mockMvc = MockMvcBuilders.standaloneSetup(new AuthController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private ResultActions send(String action, String email, String password) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/" + action)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"));
    }

    @Test
    void wrongPasswordExplainsItself() throws Exception {
        send("login", "mina@example.com", "wrong-password")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void unknownEmailGivesTheSameAnswerAsWrongPassword() throws Exception {
        send("login", "nobody@example.com", "wrong-password")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void takenEmailExplainsItself() throws Exception {
        send("register", "mina@example.com", "long-enough")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email already registered"));
    }

    @Test
    void shortPasswordExplainsItself() throws Exception {
        send("register", "new@example.com", "abc")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Password must be at least 6 characters"));
    }
}
