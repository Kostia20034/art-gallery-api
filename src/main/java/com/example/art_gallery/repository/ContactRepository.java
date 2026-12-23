package com.example.art_gallery.repository;

import com.example.art_gallery.model.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Reads and saves contact messages in the database. Spring supplies the usual
// actions (find, save, delete), so nothing else is needed here.
@Repository
public interface ContactRepository extends JpaRepository<Contact, Integer> {
}
