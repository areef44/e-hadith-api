package com.hadith.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hadith.dto.ApiSuccessResponse;
import com.hadith.dto.authentication.RecoveryCodeResponse;
import com.hadith.dto.authentication.TwoFactorCodeRequest;
import com.hadith.dto.authentication.TwoFactorSetupResponse;
import com.hadith.services.TwoFactorService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/2fa")
@RequiredArgsConstructor
public class TwoFactorController {
    
    private final TwoFactorService twoFactorService;

    @PostMapping("/setup")
    public ResponseEntity<ApiSuccessResponse<TwoFactorSetupResponse>> setup(Authentication auth){
        return ResponseEntity.ok(ApiSuccessResponse.ok("success", twoFactorService.setup(Long.valueOf(auth.getName()))));
    }

    @PostMapping("/enable")
    public ResponseEntity<ApiSuccessResponse<RecoveryCodeResponse>> enable(
        Authentication auth, @Valid @RequestBody TwoFactorCodeRequest request
    ){
        List<String> codes = twoFactorService.enable(Long.valueOf(auth.getName()), request.getCode());
        return ResponseEntity.ok(ApiSuccessResponse.ok("success", new RecoveryCodeResponse(codes)));
    }

    @PostMapping("/disable")
    public ResponseEntity<ApiSuccessResponse<Void>> disable(
        Authentication auth, @Valid @RequestBody TwoFactorCodeRequest request
    ){
        twoFactorService.disable(Long.valueOf(auth.getName()), request.getCode());
        return ResponseEntity.ok(ApiSuccessResponse.ok("success"));
    }
}
