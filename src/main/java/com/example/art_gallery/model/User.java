package com.example.art_gallery.model;

import jakarta.persistence.*;

// An account, stored as a row in the "users" table. Visitors do not need one;
// it exists so the admin can log in.
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // Each email can have only one account
    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;  // stored scrambled (hashed), never as plain text

    // New accounts get no admin rights unless they are given on purpose
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.ROLE_USER;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}
