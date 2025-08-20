package com.example.forumhub.config;

import com.example.forumhub.domain.user.User;
import com.example.forumhub.domain.user.UserRepository;
import com.example.forumhub.domain.user.UserRole;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initUsers(UserRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (!repo.existsByUsername("admin")) {
                repo.save(User.builder()
                        .username("admin")
                        .password(encoder.encode("123456"))
                        .role(UserRole.ADMIN)
                        .build());
            }
            if (!repo.existsByUsername("user")) {
                repo.save(User.builder()
                        .username("user")
                        .password(encoder.encode("123456"))
                        .role(UserRole.USER)
                        .build());
            }
        };
    }
}