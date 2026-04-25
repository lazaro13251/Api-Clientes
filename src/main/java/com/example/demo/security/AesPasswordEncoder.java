package com.example.demo.security;

import com.example.demo.service.EncryptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AesPasswordEncoder implements PasswordEncoder {

    private final EncryptionService encryptionService;

    @Override
    public String encode(CharSequence rawPassword) {
        return encryptionService.encrypt(rawPassword.toString());
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        try {
            String decrypted = encryptionService.decrypt(encodedPassword);
            return decrypted.equals(rawPassword.toString());
        } catch (Exception e) {
            return false;
        }
    }
}
