package com.hadith.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hadith.dto.ApiSuccessResponse;
import com.hadith.dto.authentication.AuthResponse;
import com.hadith.dto.authentication.LoginRequest;
import com.hadith.dto.authentication.MfaVerifyRequest;
import com.hadith.dto.authentication.RefreshRequest;
import com.hadith.dto.authentication.RegisterRequest;
import com.hadith.dto.authentication.ResendOtpRequest;
import com.hadith.dto.authentication.VerifyEmailRequest;
import com.hadith.services.AuthService;
import com.hadith.services.RefreshTokenService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/register")
    public ResponseEntity<ApiSuccessResponse<Void>> register(@Valid @RequestBody RegisterRequest request){
        authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiSuccessResponse.ok("success"));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiSuccessResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request){
        return ResponseEntity.ok(ApiSuccessResponse.ok("success", authService.login(request)));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiSuccessResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshRequest request){
        return ResponseEntity.ok(ApiSuccessResponse.ok("success", refreshTokenService.refresh(request.getRefreshToken())));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiSuccessResponse<Void>> logout(@Valid @RequestBody RefreshRequest request){
        refreshTokenService.logout(request.getRefreshToken());
        return ResponseEntity.ok(ApiSuccessResponse.ok("success"));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<ApiSuccessResponse<Void>> verifyEmail(@Valid @RequestBody VerifyEmailRequest request){
        authService.verifyEmail(request);
        return ResponseEntity.ok(ApiSuccessResponse.ok("success"));
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<ApiSuccessResponse<Void>> resendOtp(@Valid @RequestBody ResendOtpRequest request){
        authService.resendOtp(request);
        return ResponseEntity.ok(ApiSuccessResponse.ok("success"));
    }

    @PostMapping("/2fa/verify")
    public ResponseEntity<ApiSuccessResponse<AuthResponse>> verifyMfa(@Valid @RequestBody MfaVerifyRequest request){
        return ResponseEntity.ok(ApiSuccessResponse.ok("success", authService.verifyMfa(request)));
    }
}
