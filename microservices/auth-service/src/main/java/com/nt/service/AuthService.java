package com.nt.service;

import com.nt.entity.UserCredential;
import com.nt.repository.UserCredentialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserCredentialRepository repository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtService jwtService;

    public String saveUser(UserCredential credential) {
        if(credential.getRole() == null || credential.getRole().isEmpty()) {
            credential.setRole("USER");
        }
        credential.setPassword(passwordEncoder.encode(credential.getPassword()));
        repository.save(credential);
        return "User added to the system";
    }

    public String generateToken(String username) {
        Optional<UserCredential> user = repository.findByName(username);
        String role = user.isPresent() ? user.get().getRole() : "USER";
        return jwtService.generateToken(username, role);
    }

    public void validateToken(String token) {
        jwtService.validateToken(token);
    }
}
