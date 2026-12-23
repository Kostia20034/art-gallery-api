package com.example.art_gallery.model;

// What an account may do. Only ROLE_ADMIN can log in; ROLE_USER remains for old
// accounts made when the site still had a sign-up.
public enum Role {
    ROLE_USER,
    ROLE_ADMIN
}
