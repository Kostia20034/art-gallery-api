package com.example.art_gallery.controller;

import com.example.art_gallery.exceptions.GlobalExceptionHandler;
import com.example.art_gallery.model.Role;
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

// Checks the login: the right password works, and every kind of wrong login gets
// the same answer. Uses a fake repository, so it needs no database
class AuthControllerTest {

    private MockMvc mockMvc;

    // Makes a test account with a scrambled password, like the real ones
    private static User account(String email, String password, Role role, BCryptPasswordEncoder encoder) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(encoder.encode(password));
        user.setRole(role);
        return user;
    }

    @BeforeEach
    void setUp() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
        UserRepository users = mock(UserRepository.class);
        when(users.findByEmail("solomiia@example.com"))
                .thenReturn(Optional.of(account("solomiia@example.com", "correct-password", Role.ROLE_ADMIN, encoder)));
        // An account made by the old public sign-up
        when(users.findByEmail("mina@example.com"))
                .thenReturn(Optional.of(account("mina@example.com", "correct-password", Role.ROLE_USER, encoder)));

        JwtUtil jwt = mock(JwtUtil.class);
        when(jwt.generateToken("solomiia@example.com", "ROLE_ADMIN")).thenReturn("admin-token");

        AuthService service = new AuthService(users, encoder, jwt);
        mockMvc = MockMvcBuilders.standaloneSetup(new AuthController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private ResultActions login(String email, String password) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"));
    }

    @Test
    void adminCanLogIn() throws Exception {
        login("solomiia@example.com", "correct-password")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("admin-token"));
    }

    @Test
    void wrongPasswordExplainsItself() throws Exception {
        login("solomiia@example.com", "wrong-password")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void unknownEmailGivesTheSameAnswerAsWrongPassword() throws Exception {
        login("nobody@example.com", "wrong-password")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void oldVisitorAccountsCannotLogIn() throws Exception {
        login("mina@example.com", "correct-password")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void thereIsNoSignUp() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"new@example.com\",\"password\":\"long-enough\"}"))
                .andExpect(status().isNotFound());
    }
}
