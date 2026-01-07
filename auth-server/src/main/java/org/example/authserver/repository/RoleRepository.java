package org.example.authserver.repository;

import org.example.authserver.entity.AppRole;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<AppRole, String > {

}