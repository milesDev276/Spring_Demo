package com.firstapp.demo.controller;

import com.firstapp.demo.dto.LoginRequest;
import com.firstapp.demo.dto.LoginResponse;
import com.firstapp.demo.dto.RegisterRequest;
import com.firstapp.demo.payload.response.ApiResponse;
import com.firstapp.demo.payload.response.RegisterResponse;
import com.firstapp.demo.service.AuthService;

import java.io.ByteArrayInputStream;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
        ApiResponse<RegisterResponse> apiResponse = new ApiResponse<>(true, "Register success", response);
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/users/import")
    public ResponseEntity<String> importUsers(@RequestParam("file") MultipartFile file) {

        authService.importUsersFromCsv(file);

        return ResponseEntity.ok("Import success");
    }

    @GetMapping("/users/export")
    public ResponseEntity<InputStreamResource> exportUsers() {

        ByteArrayInputStream csv = authService.exportUsersToCsv();

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=users.csv");

        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(new InputStreamResource(csv));
    }
}