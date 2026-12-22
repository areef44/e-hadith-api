package com.hadith.models.entities;

import java.time.Instant;

import com.hadith.models.enums.AuthProvider;
import com.hadith.models.enums.Role;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name= "tbl_app_user")
@Getter
@Setter
public class AppUser {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length= 255)
    private String email;

    @Column(length = 100)
    private String password;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AuthProvider authProvider = AuthProvider.LOCAL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.USER;

    @Column(unique = true, length = 64)
    private String googleSub;

    @Column(nullable = false)
    private boolean emailVerified = false;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(length = 255)
    private String totpSecretEncrypted;

    @Column(columnDefinition = "boolean not null default false")
    private boolean totpEnabled = false;

    private Long totpLastUsedStep;

    @Column(columnDefinition = "integer not null default 0")
    private int totpFailedAttempts = 0;

    private Instant totpLockedUntil;
}
