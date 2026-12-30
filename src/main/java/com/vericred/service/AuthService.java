package com.vericred.service;

import com.vericred.dto.AuthResponse;
import com.vericred.dto.LoginRequest;
import com.vericred.entity.User;
import com.vericred.repository.UserRepository;
import com.vericred.security.JwtService;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationProvider authenticationProvider;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationProvider authenticationProvider,
            UserRepository userRepository,
            JwtService jwtService) {
        this.authenticationProvider = authenticationProvider;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest request) {

        authenticationProvider.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        return new AuthResponse(
                token,
                "Bearer",
                user.getEmail(),
                user.getFullName(),
                user.getRole().name()
        );
    }
}
