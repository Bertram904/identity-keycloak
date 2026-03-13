package com.embedded.smartlocker.modules.auth.controller;

import com.embedded.smartlocker.core.common.ApiResponse;
import com.embedded.smartlocker.modules.auth.dto.request.LoginRequest;
import com.embedded.smartlocker.modules.auth.dto.request.LogoutRequest;
import com.embedded.smartlocker.modules.auth.dto.request.RegisterRequest;
import com.embedded.smartlocker.modules.auth.dto.response.AuthResponse;
import com.embedded.smartlocker.modules.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthController {

    AuthService authService;

    @PostMapping("/register")
    public ApiResponse<String> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ApiResponse.success("User registered successfully");
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }

    @PostMapping("/logout")
    public ApiResponse<String> logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(request);
        return ApiResponse.success("Logged out successfully");
    }
}