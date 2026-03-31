package com.btg.funds.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.btg.funds.domain.model.Client;
import com.btg.funds.dto.request.LoginRequest;
import com.btg.funds.dto.request.RegisterRequest;
import com.btg.funds.dto.response.AuthResponse;
import com.btg.funds.exception.ApiException;
import com.btg.funds.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final ClientService clientService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {
        Client client = clientService.register(request);
        return buildAuthResponse(client);
    }

    public AuthResponse login(LoginRequest request) {
        Client client = clientService.findByEmail(request.getEmail());
        if (!passwordEncoder.matches(request.getPassword(), client.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        return buildAuthResponse(client);
    }

    private AuthResponse buildAuthResponse(Client client) {
        return AuthResponse.builder()
                .token(jwtService.generateToken(client))
                .clientId(client.getId())
                .fullName(client.getFullName())
                .email(client.getEmail())
                .roles(client.getRoles())
                .build();
    }
}