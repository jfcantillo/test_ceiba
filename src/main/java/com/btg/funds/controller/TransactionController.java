package com.btg.funds.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.btg.funds.domain.model.Client;
import com.btg.funds.dto.response.TransactionResponse;
import com.btg.funds.service.ClientService;
import com.btg.funds.service.TransactionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    private final ClientService clientService;

    @GetMapping("/me")
    public List<TransactionResponse> myTransactions(Authentication authentication) {
        Client client = clientService.getCurrentClient(authentication);
        return transactionService.findByClientId(client.getId()).stream()
                .map(tx -> TransactionResponse.builder()
                        .id(tx.getId())
                        .clientId(tx.getClientId())
                        .clientName(tx.getClientName())
                        .fundId(tx.getFundId())
                        .fundName(tx.getFundName())
                        .type(tx.getType())
                        .amount(tx.getAmount())
                        .createdAt(tx.getCreatedAt())
                        .notificationChannel(tx.getNotificationChannel())
                        .notificationTarget(tx.getNotificationTarget())
                        .build())
                .toList();
    }
}