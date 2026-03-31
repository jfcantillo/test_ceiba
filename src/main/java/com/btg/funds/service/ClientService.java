package com.btg.funds.service;

import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.btg.funds.domain.enums.Role;
import com.btg.funds.domain.model.Client;
import com.btg.funds.dto.request.RegisterRequest;
import com.btg.funds.exception.ApiException;
import com.btg.funds.repository.ClientRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;

    public Client register(RegisterRequest request) {
        if (clientRepository.existsByEmail(request.getEmail())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
        }

        Client client = Client.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .notificationPreference(request.getNotificationPreference())
                .roles(Set.of(Role.ROLE_CLIENT))
                .build();

        return clientRepository.save(client);
    }

    public Client findByEmail(String email) {
        return clientRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Client not found"));
    }

    public Client getCurrentClient(Authentication authentication) {
        return findByEmail(authentication.getName());
    }
}