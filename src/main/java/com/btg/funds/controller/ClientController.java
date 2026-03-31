package com.btg.funds.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.btg.funds.domain.model.Client;
import com.btg.funds.dto.response.ClientProfileResponse;
import com.btg.funds.service.ClientService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @GetMapping("/me")
    public ClientProfileResponse me(Authentication authentication) {
        Client client = clientService.getCurrentClient(authentication);
        return ClientProfileResponse.builder()
                .id(client.getId())
                .fullName(client.getFullName())
                .email(client.getEmail())
                .phone(client.getPhone())
                .notificationPreference(client.getNotificationPreference())
                .balance(client.getBalance())
                .activeFunds(client.getActiveFunds())
                .build();
    }
}