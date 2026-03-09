package com.cts.promoengine.modules.identity.controller;

import com.cts.promoengine.common.ApiResponse;
import com.cts.promoengine.modules.identity.dto.AuthDtos;
import com.cts.promoengine.modules.identity.service.AuthService;
import jakarta.annotation.PostConstruct;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    @PostConstruct
    public void initAdmin() {
        authService.createAdminIfNotExists();
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthDtos.AuthResponse>> login(
            @Valid @RequestBody AuthDtos.LoginRequest request) {
        var response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok("Login successful", response));
    }

    @PostMapping("/customer/signup")
    public ResponseEntity<ApiResponse<Void>> signupCustomer(
            @Valid @RequestBody AuthDtos.CustomerSignupRequest request) {
        authService.signupCustomer(request);
        return ResponseEntity.ok(ApiResponse.ok("Customer registered successfully", null));
    }

    @PostMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> createStaffUser(
            @Valid @RequestBody AuthDtos.AdminCreateUserRequest request) {
        authService.createStaffUser(request);
        return ResponseEntity.ok(ApiResponse.ok("Staff user created successfully", null));
    }
}

