package com.firstapp.demo.service;

import java.io.ByteArrayInputStream;

import org.springframework.web.multipart.MultipartFile;

import com.firstapp.demo.dto.LoginRequest;
import com.firstapp.demo.dto.LoginResponse;
import com.firstapp.demo.dto.RegisterRequest;
import com.firstapp.demo.payload.response.RegisterResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    RegisterResponse register(RegisterRequest request);

    void importUsersFromCsv(MultipartFile file);

    public ByteArrayInputStream exportUsersToCsv();
}