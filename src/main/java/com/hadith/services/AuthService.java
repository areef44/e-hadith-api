package com.hadith.services;

import com.hadith.security.MailService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.hadith.dto.authentication.AuthResponse;
import com.hadith.dto.authentication.LoginRequest;
import com.hadith.dto.authentication.MfaVerifyRequest;
import com.hadith.dto.authentication.RegisterRequest;
import com.hadith.dto.authentication.ResendOtpRequest;
import com.hadith.dto.authentication.VerifyEmailRequest;
import com.hadith.exceptions.BadRequestException;
import com.hadith.exceptions.DuplicateResourceException;
import com.hadith.exceptions.TooManyRequestException;
import com.hadith.exceptions.UnauthorizedException;
import com.hadith.models.entities.AppUser;
import com.hadith.models.enums.AuthProvider;
import com.hadith.models.enums.OtpPurpose;
import com.hadith.models.enums.Role;
import com.hadith.models.repository.AppUserRepo;
import com.hadith.security.JwtService;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final TwoFactorService twoFactorService;
    private final MailService mailService;
    private final AppUserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final OtpService otpService;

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
        user.setEmailVerified(false);
        AppUser saved = userRepo.save(user);

        String code = otpService.issue(saved, OtpPurpose.EMAIL_VERIFY);
        mailService.sendOtp(saved.getEmail(), code);
    }

    @Transactional(noRollbackFor = BadRequestException.class)
    public void verifyEmail(VerifyEmailRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        AppUser user = userRepo.findByEmail(email).orElseThrow(() -> new BadRequestException("Kode OTP tidak valid atau kedaluwarsa"));
        if(user.isEmailVerified()){
            throw new BadRequestException("Email sudah terverifikasi");
        }
        otpService.verify(user, OtpPurpose.EMAIL_VERIFY, request.getCode());
        user.setEmailVerified(true);
    }

    @Transactional
    public void resendOtp(ResendOtpRequest request){
        String email = request.getEmail().trim().toLowerCase();
        userRepo.findByEmail(email).filter(u -> !u.isEmailVerified() && u.getAuthProvider() == AuthProvider.LOCAL).ifPresent(u -> {
            String code = otpService.issue(u, OtpPurpose.EMAIL_VERIFY);
            mailService.sendOtp(u.getEmail(), code);
        });
    }

    private AuthResponse issueTokens(AppUser user){
        return new AuthResponse(jwtService.generate(user), refreshTokenService.issue(user), "Bearer", jwtService.accessTtlSeconds());
    }

    @Transactional(noRollbackFor = { BadRequestException.class, TooManyRequestException.class})
    public AuthResponse verifyMfa(MfaVerifyRequest request){
        Long userId = jwtService.parseMfaToken(request.getMfaToken());
        AppUser user = userRepo.findById(userId).orElseThrow(() -> new UnauthorizedException("Sesi login tidak valid atau kedaluwarsa"));
        if(!user.isEnabled() || !user.isTotpEnabled()){
            throw new UnauthorizedException("Sesi login tidak valid atau kedaluwarsa");
        }
        twoFactorService.assertValid(user, request.getCode());
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request){
        String email = request.getEmail().trim().toLowerCase();
        AppUser user = userRepo.findByEmail(email).orElse(null);

        if(user == null || user.getPassword() == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Email atau Password salah");
        }

        if(!user.isEmailVerified()){
            throw new UnauthorizedException("Email belum diverifikasi");
        }

        if(!user.isEnabled()) {
            throw new UnauthorizedException("Akun dinonaktifkan");
        }
        if(user.isTotpEnabled()){
            return AuthResponse.mfa(jwtService.generateMfaToken(user));
        }
        return issueTokens(user);
    }   
}
