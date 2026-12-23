package com.example.art_gallery.service;

import com.example.art_gallery.dto.AuthResponseDTO;
import com.example.art_gallery.dto.LoginRequestDTO;
import com.example.art_gallery.exceptions.InvalidCredentialsException;
import com.example.art_gallery.model.Role;
import com.example.art_gallery.model.User;
import com.example.art_gallery.repository.UserRepository;
import com.example.art_gallery.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// Checks logins and hands out the token that proves someone is the admin
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // Only admins can log in. Accounts left over from the old sign-up get the
    // same answer as a wrong password, so nobody learns which emails exist.
    public AuthResponseDTO login(LoginRequestDTO request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())
                || user.getRole() != Role.ROLE_ADMIN) {
            throw new InvalidCredentialsException();
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        return new AuthResponseDTO(token);
    }
}
