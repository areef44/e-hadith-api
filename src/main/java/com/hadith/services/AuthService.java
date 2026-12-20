package com.hadith.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.hadith.dto.authentication.AuthResponse;
import com.hadith.dto.authentication.LoginRequest;
import com.hadith.dto.authentication.RegisterRequest;
import com.hadith.exceptions.DuplicateResourceException;
import com.hadith.exceptions.UnauthorizedException;
import com.hadith.models.entities.AppUser;
import com.hadith.models.enums.AuthProvider;
import com.hadith.models.enums.Role;
import com.hadith.models.repository.AppUserRepo;
import com.hadith.security.JwtService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final AppUserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public void register(RegisterRequest request){
        String email = request.getEmail().trim().toLowerCase();
        if(userRepo.existsByEmail(email)){
            throw new DuplicateResourceException("Email sudah terdaftar");
        }
        AppUser user = new AppUser();
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setAuthProvider(AuthProvider.LOCAL);
        user.setRole(Role.USER);
        userRepo.save(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request){
        String email = request.getEmail().trim().toLowerCase();
        AppUser user = userRepo.findByEmail(email).orElse(null);

        if(user == null || user.getPassword() == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Email atau Password salah");
        }
        if(!user.isEnabled()) {
            throw new UnauthorizedException("Akun dinonaktifkan");
        }
        return new AuthResponse(jwtService.generate(user), refreshTokenService.issue(user), "Bearer", jwtService.accessTtlSeconds());
    }   
}
