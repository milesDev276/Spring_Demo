package com.firstapp.demo.controller;

import com.firstapp.demo.dto.LoginRequest;
import com.firstapp.demo.dto.LoginResponse;
import com.firstapp.demo.dto.RegisterRequest;
import com.firstapp.demo.payload.response.ApiResponse;
import com.firstapp.demo.payload.response.RegisterResponse;
import com.firstapp.demo.service.AuthService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(@RequestBody RegisterRequest request) {
        RegisterResponse response = authService.register(request);
        ApiResponse<RegisterResponse> apiResponse =
            new ApiResponse<>(true, "Register success", response);
        return ResponseEntity.ok(apiResponse);
    }
}