package com.example.art_gallery.security;

import com.example.art_gallery.model.Role;
import com.example.art_gallery.model.User;
import com.example.art_gallery.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Checks the admin account made at startup: created when missing, never changed
// when it exists, and skipped without a password.
class AdminAccountSetupTest {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final UserRepository users = mock(UserRepository.class);

    // Acts as if the server starts with this ADMIN_EMAIL and ADMIN_PASSWORD
    private void start(String email, String password) {
        new AdminAccountSetup(users, encoder, email, password).run(null);
    }

    @Test
    void createsTheMissingAdminAccount() {
        when(users.findByEmail("solomiia@example.com")).thenReturn(Optional.empty());

        start("solomiia@example.com", "first-password");

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(users).save(saved.capture());
        assertEquals("solomiia@example.com", saved.getValue().getEmail());
        assertEquals(Role.ROLE_ADMIN, saved.getValue().getRole());
        assertTrue(encoder.matches("first-password", saved.getValue().getPassword()));
    }

    @Test
    void neverChangesAnExistingAccount() {
        when(users.findByEmail("solomiia@example.com")).thenReturn(Optional.of(new User()));

        start("solomiia@example.com", "new-password");

        verify(users, never()).save(any());
    }

    @Test
    void doesNothingWithoutAPassword() {
        start("solomiia@example.com", "");

        verify(users, never()).findByEmail(any());
        verify(users, never()).save(any());
    }
}
