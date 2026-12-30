package com.hcl.day37;

import com.hcl.day37.entity.AppUser;
import com.hcl.day37.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class Day37Application {

    public static void main(String[] args) {
        SpringApplication.run(Day37Application.class, args);
    }

    @Bean
    CommandLineRunner seedUsers(AppUserRepository repo, PasswordEncoder encoder) {
        return args -> {
            // Test credentials hashed with BCrypt
            repo.save(new AppUser("user1", encoder.encode("user123"), "ROLE_USER"));
            repo.save(new AppUser("admin1", encoder.encode("admin123"), "ROLE_ADMIN"));
        };
    }
}
