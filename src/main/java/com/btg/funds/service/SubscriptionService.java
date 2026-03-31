package com.btg.funds.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.btg.funds.domain.enums.NotificationPreference;
import com.btg.funds.domain.enums.TransactionType;
import com.btg.funds.domain.model.ActiveFund;
import com.btg.funds.domain.model.Client;
import com.btg.funds.domain.model.Fund;
import com.btg.funds.domain.model.Transaction;
import com.btg.funds.exception.ApiException;
import com.btg.funds.repository.ClientRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final FundService fundService;
    private final ClientService clientService;
    private final ClientRepository clientRepository;
    private final TransactionService transactionService;
    private final EmailNotificationService emailNotificationService;
    private final SmsNotificationService smsNotificationService;

    public Transaction subscribe(String fundId, String email) {
        Fund fund = fundService.findById(fundId);
        Client client = clientService.findByEmail(email);

        boolean alreadySubscribed = client.getActiveFunds().stream()
                .anyMatch(item -> item.getFundId().equals(fundId));
        if (alreadySubscribed) {
            throw new ApiException(HttpStatus.CONFLICT, "Client is already subscribed to this fund");
        }

        BigDecimal amount = fund.getMinimumAmount();
        if (client.getBalance().compareTo(amount) < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "No tiene saldo disponible para vincularse al fondo " + fund.getName());
        }

        client.setBalance(client.getBalance().subtract(amount));
        client.getActiveFunds().add(ActiveFund.builder()
                .fundId(fund.getId())
                .fundName(fund.getName())
                .amount(amount)
                .openedAt(Instant.now())
                .build());

        clientRepository.save(client);

        Transaction transaction = buildTransaction(client, fund, TransactionType.OPEN, amount);
        Transaction savedTransaction = transactionService.save(transaction);

        sendNotification(client, fund, savedTransaction);
        return savedTransaction;
    }

    public Transaction cancel(String fundId, String email) {
        Fund fund = fundService.findById(fundId);
        Client client = clientService.findByEmail(email);

        Optional<ActiveFund> activeFundOptional = client.getActiveFunds().stream()
                .filter(item -> item.getFundId().equals(fundId))
                .findFirst();

        if (activeFundOptional.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Client is not subscribed to this fund");
        }

        ActiveFund activeFund = activeFundOptional.get();
        client.getActiveFunds().removeIf(item -> item.getFundId().equals(fundId));
        client.setBalance(client.getBalance().add(activeFund.getAmount()));
        clientRepository.save(client);

        return transactionService.save(buildTransaction(client, fund, TransactionType.CANCEL, activeFund.getAmount()));
    }

    private Transaction buildTransaction(Client client, Fund fund, TransactionType type, BigDecimal amount) {
        return Transaction.builder()
                .id(UUID.randomUUID().toString())
                .clientId(client.getId())
                .clientName(client.getFullName())
                .fundId(fund.getId())
                .fundName(fund.getName())
                .type(type)
                .amount(amount)
                .createdAt(Instant.now())
                .notificationChannel(type == TransactionType.OPEN ? client.getNotificationPreference() : null)
                .notificationTarget(resolveTarget(client))
                .build();
    }

    private void sendNotification(Client client, Fund fund, Transaction transaction) {
        if (client.getNotificationPreference() == NotificationPreference.EMAIL) {
            emailNotificationService.notifySubscription(client, fund, transaction);
        } else {
            smsNotificationService.notifySubscription(client, fund, transaction);
        }
    }

    private String resolveTarget(Client client) {
        return client.getNotificationPreference() == NotificationPreference.EMAIL
                ? client.getEmail()
                : client.getPhone();
    }
}