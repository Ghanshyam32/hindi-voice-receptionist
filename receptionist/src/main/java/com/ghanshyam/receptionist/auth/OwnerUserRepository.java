package com.ghanshyam.receptionist.auth;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OwnerUserRepository extends JpaRepository<OwnerUser, UUID> {

    Optional<OwnerUser> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByBusinessId(UUID businessId);
}