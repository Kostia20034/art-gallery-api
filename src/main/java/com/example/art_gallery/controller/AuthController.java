package com.example.art_gallery.controller;

import com.example.art_gallery.dto.AuthResponseDTO;
import com.example.art_gallery.dto.LoginRequestDTO;
import com.example.art_gallery.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Login is for the admin only. There is no sign-up: visitors need no account.
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Checks the email and password. If they are right, the answer contains a token:
    // a digital pass the browser shows with every later admin request.
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
