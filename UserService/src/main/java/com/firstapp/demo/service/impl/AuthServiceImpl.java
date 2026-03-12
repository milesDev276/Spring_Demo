package com.firstapp.demo.service.impl;

import com.firstapp.demo.dto.LoginRequest;
import com.firstapp.demo.dto.LoginResponse;
import com.firstapp.demo.dto.RegisterRequest;
import com.firstapp.demo.entity.User;
// import com.firstapp.demo.event.RegisterEvent;
import com.firstapp.demo.payload.response.RegisterResponse;
import com.firstapp.demo.repository.UserRepository;
import com.firstapp.demo.service.AuthService;
import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AuthServiceImpl implements AuthService {
    // private final RabbitTemplate rabbitTemplate;
    private final UserRepository userRepository;
    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);
    @Autowired
    private PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
        // this.rabbitTemplate = rabbitTemplate;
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

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        // hash password
        String hashedPassword = passwordEncoder.encode(request.getPassword());

        // create user
        User user = new User();
        user.setEmail(request.getEmail());
        user.setName(request.getName());
        user.setPassword(hashedPassword);

        // save database
        user = userRepository.save(user);

        // ghi file CSV
        writeUserToCsv(user);

        // publish event
        // RegisterEvent event =
        // new RegisterEvent(user.getId(), user.getEmail(), user.getName());

        // rabbitTemplate.convertAndSend(
        // "user_exchange",
        // "user.register",
        // event
        // );

        return new RegisterResponse(
                user.getId(),
                user.getName(),
                user.getEmail());
    }

    @Override
    public void importUsersFromCsv(MultipartFile file) {

        try (
                CSVReader reader = new CSVReader(
                        new InputStreamReader(file.getInputStream()))) {

            String[] line;

            boolean isHeader = true;

            List<User> users = new ArrayList<>();

            while ((line = reader.readNext()) != null) {

                if (isHeader) {
                    isHeader = false;
                    continue;
                }

                String name = line[0];
                String email = line[1];
                String password = line[2];

                if (userRepository.findByEmail(email).isPresent()) {
                    continue;
                }

                User user = new User();
                user.setName(name);
                user.setEmail(email);
                user.setPassword(passwordEncoder.encode(password));

                users.add(user);
            }

            userRepository.insert(users);

        } catch (Exception e) {
            logger.error("Error importing CSV", e);
            throw new RuntimeException("Error importing CSV", e);
        }
    }

    @Override
    public ByteArrayInputStream exportUsersToCsv() {

        List<User> users = userRepository.findAll();

        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
                CSVWriter writer = new CSVWriter(new OutputStreamWriter(out))) {

            // header
            String[] header = { "id", "name", "email" };
            writer.writeNext(header);

            // data
            for (User user : users) {
                String[] data = {
                        user.getId().toString(),
                        user.getName(),
                        user.getEmail()
                };
                writer.writeNext(data);
            }

            writer.flush();

            return new ByteArrayInputStream(out.toByteArray());

        } catch (Exception e) {
            throw new RuntimeException("Fail to export CSV", e);
        }
    }

    private void writeUserToCsv(User user) {

        String filePath = "users.csv";
        File file = new File(filePath);

        try (FileWriter writer = new FileWriter(file, true)) {

            if (file.length() == 0) {
                writer.append("id,name,email\n");
            }

            writer.append(user.getId())
                    .append(",")
                    .append(user.getName())
                    .append(",")
                    .append(user.getEmail())
                    .append("\n");

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}