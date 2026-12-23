package com.example.art_gallery.security;

import com.example.art_gallery.model.Role;
import com.example.art_gallery.model.User;
import com.example.art_gallery.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// There is no sign-up, so this is how a new database gets its admin: with both
// ADMIN_EMAIL and ADMIN_PASSWORD set, a missing admin account is created at
// startup. An account that already exists is never changed.
@Component
public class AdminAccountSetup implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminAccountSetup.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public AdminAccountSetup(UserRepository userRepository,
                             PasswordEncoder passwordEncoder,
                             @Value("${admin.email:}") String adminEmail,
                             @Value("${admin.password:}") String adminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        // Not set up, or the admin already exists: nothing to do
        if (adminEmail.isBlank() || adminPassword.isBlank()) return;
        if (userRepository.findByEmail(adminEmail).isPresent()) return;

        User admin = new User();
        admin.setEmail(adminEmail);
        // Only a scrambled (hashed) version of the password is stored
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRole(Role.ROLE_ADMIN);
        userRepository.save(admin);
        log.info("Created the admin account from ADMIN_EMAIL");
    }
}
