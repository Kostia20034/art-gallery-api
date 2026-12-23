package com.example.art_gallery.repository;

import com.example.art_gallery.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

// Reads and saves accounts in the database
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    // Finds an account by email. "Optional" means there may not be one.
    Optional<User> findByEmail(String email);
}
