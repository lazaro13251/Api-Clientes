package com.example.demo.config;

import com.example.demo.model.Address;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.EncryptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final EncryptionService encryptionService;

    @Value("${app.timezone}")
    private String timezone;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            if (userRepository.count() == 0) {
                User user1 = new User();
                user1.setEmail("user1@mail.com");
                user1.setName("user1");
                user1.setPhone("+1 55 555 555 55");
                user1.setPassword(encryptionService.encrypt("7c4a8d09ca3762af61e59520943dc26494f8941b"));
                user1.setTaxId("AARR990101XXX");
                user1.setCreatedAtWithZone(timezone);

                Address addr1 = new Address(1, "workaddress", "street No. 1", "UK");
                Address addr2 = new Address(2, "homeaddress", "street No. 2", "AU");
                user1.setAddresses(List.of(addr1, addr2));

                userRepository.save(user1);

                User user2 = new User();
                user2.setEmail("user2@mail.com");
                user2.setName("user2");
                user2.setPhone("+1 55 555 555 56");
                user2.setPassword(encryptionService.encrypt("password123"));
                user2.setTaxId("BBRR990101XXX");
                user2.setCreatedAtWithZone(timezone);
                userRepository.save(user2);

                User user3 = new User();
                user3.setEmail("user3@mail.com");
                user3.setName("user3");
                user3.setPhone("+1 55 555 555 57");
                user3.setPassword(encryptionService.encrypt("password456"));
                user3.setTaxId("CCRR990101XXX");
                user3.setCreatedAtWithZone(timezone);
                userRepository.save(user3);
                
                System.out.println("Initial 3 users loaded into MongoDB.");
            }
        };
    }
}
