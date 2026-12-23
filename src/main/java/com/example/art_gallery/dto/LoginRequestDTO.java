package com.example.art_gallery.dto;

import jakarta.validation.constraints.NotBlank;

// What the login page sends: an email and a password, neither may be empty
public class LoginRequestDTO {

    @NotBlank(message = "Email cannot be blank")
    private String email;

    @NotBlank(message = "Password cannot be blank")
    private String password;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
