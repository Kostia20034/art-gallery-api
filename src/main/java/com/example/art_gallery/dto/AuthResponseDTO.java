package com.example.art_gallery.dto;

// The answer to a successful login: a token, the admin's digital pass
public class AuthResponseDTO {
    private String token;

    public AuthResponseDTO(String token) {
        this.token = token;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}
