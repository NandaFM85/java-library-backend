package com.perpustakaan.librarybackend;

import com.perpustakaan.librarybackend.model.User;
import com.perpustakaan.librarybackend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Cek jika admin sudah ada, jika belum, buat baru
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setFullName("Administrator");
            admin.setUsername("admin");
            admin.setEmail("admin@perpustakaan.com");
            admin.setPassword(passwordEncoder.encode("admin123")); // Ganti dengan password yang kuat
            admin.setRole(User.Role.ADMIN);

            userRepository.save(admin);
            System.out.println(">>> Admin user created successfully!");
        }
    }
}