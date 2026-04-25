package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.EncryptionService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/login")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final EncryptionService encryptionService;

    @PostMapping
    public ResponseEntity<Object> login(@RequestBody LoginRequest request) {
        return userRepository.findByTaxId(request.getTaxId())
                .map(user -> {
                    String decryptedPassword = encryptionService.decrypt(user.getPassword());
                    if (decryptedPassword.equals(request.getPassword())) {
                        return ResponseEntity.ok((Object) "Login successful");
                    }
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body((Object) "Invalid credentials");
                })
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body((Object) "User not found"));
    }

    @Data
    public static class LoginRequest {
        private String taxId;
        private String password;
    }
}
