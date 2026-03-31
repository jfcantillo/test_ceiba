package com.btg.funds.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;

import com.btg.funds.domain.enums.FundCategory;
import com.btg.funds.domain.enums.NotificationPreference;
import com.btg.funds.domain.enums.Role;
import com.btg.funds.domain.enums.TransactionType;
import com.btg.funds.domain.model.Client;
import com.btg.funds.domain.model.Fund;
import com.btg.funds.domain.model.Transaction;
import com.btg.funds.exception.ApiException;
import com.btg.funds.repository.ClientRepository;

class SubscriptionServiceTest {

    private FundService fundService;
    private ClientService clientService;
    private ClientRepository clientRepository;
    private TransactionService transactionService;
    private EmailNotificationService emailNotificationService;
    private SmsNotificationService smsNotificationService;
    private SubscriptionService subscriptionService;

    @BeforeEach
    void setUp() {
        fundService = mock(FundService.class);
        clientService = mock(ClientService.class);
        clientRepository = mock(ClientRepository.class);
        transactionService = mock(TransactionService.class);
        emailNotificationService = mock(EmailNotificationService.class);
        smsNotificationService = mock(SmsNotificationService.class);

        subscriptionService = new SubscriptionService(
                fundService,
                clientService,
                clientRepository,
                transactionService,
                emailNotificationService,
                smsNotificationService);
    }

    @Test
    void shouldSubscribeSuccessfully() {
        Fund fund = Fund.builder()
                .id("1")
                .name("FPV_BTG_PACTUAL_RECAUDADORA")
                .minimumAmount(new BigDecimal("75000"))
                .category(FundCategory.FPV)
                .active(true)
                .build();

        Client client = Client.builder()
                .id("c1")
                .fullName("Jaime Cantillo")
                .email("jaime@mail.com")
                .phone("3001234567")
                .notificationPreference(NotificationPreference.EMAIL)
                .balance(new BigDecimal("500000"))
                .activeFunds(new ArrayList<>())
                .roles(new HashSet<>(java.util.Set.of(Role.ROLE_CLIENT)))
                .build();

        when(fundService.findById("1")).thenReturn(fund);
        when(clientService.findByEmail("jaime@mail.com")).thenReturn(client);
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionService.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Transaction response = subscriptionService.subscribe("1", "jaime@mail.com");

        assertEquals(TransactionType.OPEN, response.getType());
        assertEquals(new BigDecimal("425000"), client.getBalance());
        assertEquals(1, client.getActiveFunds().size());
        verify(emailNotificationService).notifySubscription(eq(client), eq(fund), any(Transaction.class));
    }

    @Test
    void shouldFailWhenBalanceIsInsufficient() {
        Fund fund = Fund.builder()
                .id("4")
                .name("FDO-ACCIONES")
                .minimumAmount(new BigDecimal("250000"))
                .category(FundCategory.FIC)
                .active(true)
                .build();

        Client client = Client.builder()
                .id("c1")
                .fullName("Jaime Cantillo")
                .email("jaime@mail.com")
                .phone("3001234567")
                .notificationPreference(NotificationPreference.SMS)
                .balance(new BigDecimal("100000"))
                .activeFunds(new ArrayList<>())
                .roles(new HashSet<>(java.util.Set.of(Role.ROLE_CLIENT)))
                .build();

        when(fundService.findById("4")).thenReturn(fund);
        when(clientService.findByEmail("jaime@mail.com")).thenReturn(client);

        ApiException ex = assertThrows(ApiException.class,
                () -> subscriptionService.subscribe("4", "jaime@mail.com"));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertTrue(ex.getMessage().contains("No tiene saldo disponible"));
        verify(transactionService, never()).save(any());
    }

    @Test
    void shouldCancelSuccessfully() {
        Fund fund = Fund.builder()
                .id("1")
                .name("FPV_BTG_PACTUAL_RECAUDADORA")
                .minimumAmount(new BigDecimal("75000"))
                .category(FundCategory.FPV)
                .active(true)
                .build();

        Client client = Client.builder()
                .id("c1")
                .fullName("Jaime Cantillo")
                .email("jaime@mail.com")
                .phone("3001234567")
                .notificationPreference(NotificationPreference.EMAIL)
                .balance(new BigDecimal("425000"))
                .activeFunds(new ArrayList<>(java.util.List.of(
                        com.btg.funds.domain.model.ActiveFund.builder()
                                .fundId("1")
                                .fundName("FPV_BTG_PACTUAL_RECAUDADORA")
                                .amount(new BigDecimal("75000"))
                                .build())))
                .roles(new HashSet<>(java.util.Set.of(Role.ROLE_CLIENT)))
                .build();

        when(fundService.findById("1")).thenReturn(fund);
        when(clientService.findByEmail("jaime@mail.com")).thenReturn(client);
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionService.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Transaction response = subscriptionService.cancel("1", "jaime@mail.com");

        assertEquals(TransactionType.CANCEL, response.getType());
        assertEquals(new BigDecimal("500000"), client.getBalance());
        assertTrue(client.getActiveFunds().isEmpty());

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionService).save(captor.capture());
        assertEquals(TransactionType.CANCEL, captor.getValue().getType());
    }
}