package org.example.authserver;

import org.example.authserver.entity.AppRole;
import org.example.authserver.entity.AppUser;
import org.example.authserver.repository.RoleRepository;
import org.example.authserver.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.UUID;

@SpringBootApplication
public class AuthServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServerApplication.class, args);
    }

    @Bean
    CommandLineRunner commandLineRunner(UserRepository userRepository,
                                        RoleRepository roleRepository,
                                        PasswordEncoder passwordEncoder) {
        return args -> {
            // Créer les rôles s'ils n'existent pas
            if (roleRepository.count() == 0) {
                roleRepository.save(AppRole.builder().nom("USER").build());
                roleRepository.save(AppRole.builder().nom("ADMIN").build());
            }

            AppRole roleUser = roleRepository.findById("USER").orElse(null);
            AppRole roleAdmin = roleRepository.findById("ADMIN").orElse(null);

            // Créer les utilisateurs si la base est vide
            if (userRepository.count() == 0) {
                // Utilisateur standard
                userRepository.save(AppUser.builder()
                        .id(UUID.randomUUID().toString())
                        .username("user")
                        .password(passwordEncoder.encode("1234"))
                        .email("user@example.com")
                        .roles(List.of(roleUser))
                        .build());

                // Administrateur
                userRepository.save(AppUser.builder()
                        .id(UUID.randomUUID().toString())
                        .username("admin")
                        .password(passwordEncoder.encode("1234"))
                        .email("admin@example.com")
                        .roles(List.of(roleUser, roleAdmin))
                        .build());

                System.out.println(">>> Utilisateurs et Roles initialises !");
            }
        };
    }
}
