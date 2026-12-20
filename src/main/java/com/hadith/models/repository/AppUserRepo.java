package com.hadith.models.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hadith.models.entities.AppUser;


public interface AppUserRepo extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<AppUser>  findByGoogleSub(String googleSub);
}
