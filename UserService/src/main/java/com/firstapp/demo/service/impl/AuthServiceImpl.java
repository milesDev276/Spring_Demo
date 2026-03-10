package com.firstapp.demo.service.impl;

import com.firstapp.demo.dto.LoginRequest;
import com.firstapp.demo.dto.LoginResponse;
import com.firstapp.demo.dto.RegisterRequest;
import com.firstapp.demo.entity.User;
import com.firstapp.demo.event.RegisterEvent;
import com.firstapp.demo.payload.response.RegisterResponse;
import com.firstapp.demo.repository.UserRepository;
import com.firstapp.demo.service.AuthService;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    private final RabbitTemplate rabbitTemplate;
    private final UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository userRepository, RabbitTemplate rabbitTemplate) {
        this.userRepository = userRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        return new LoginResponse("Login successful", user.getEmail());
    }

    @Override
    public RegisterResponse register(RegisterRequest request) {
        if(userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }
        User user = new User();
        user.setEmail(request.getEmail());

        String hashedPassword = passwordEncoder.encode(request.getPassword());

        user.setPassword(hashedPassword);
        user.setName(request.getName());
        userRepository.save(user);

        RegisterEvent event =
                new RegisterEvent(user.getId(), user.getEmail(), user.getName());

        rabbitTemplate.convertAndSend(
                "user_exchange",
                "",
                event
        );
        return new RegisterResponse(
            user.getId(),
            user.getName(),
            user.getEmail()
    );
    }
    
}