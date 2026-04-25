package com.example.demo.security;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String taxId) throws UsernameNotFoundException {
        User user = userRepository.findByTaxId(taxId)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con RFC: " + taxId));

        return new org.springframework.security.core.userdetails.User(
                user.getTaxId(),
                user.getPassword(),
                new ArrayList<>() // Authorities/Roles (vacio por ahora)
        );
    }
}
