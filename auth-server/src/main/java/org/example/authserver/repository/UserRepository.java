package org.example.authserver.repository;

import org.example.authserver.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long > {
    AppUser findByUsername ( String username ) ;
    Optional<AppUser> findByEmail(String email);

    boolean existsByEmail(String email);

}
