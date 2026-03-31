package com.btg.funds.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.btg.funds.dto.request.SubscriptionRequest;
import com.btg.funds.dto.response.MessageResponse;
import com.btg.funds.service.SubscriptionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping("/subscribe")
    public MessageResponse subscribe(@Valid @RequestBody SubscriptionRequest request, Authentication authentication) {
        var transaction = subscriptionService.subscribe(request.getFundId(), authentication.getName());
        return new MessageResponse("Suscripción realizada con éxito. Transacción: " + transaction.getId());
    }

    @PostMapping("/cancel")
    public MessageResponse cancel(@Valid @RequestBody SubscriptionRequest request, Authentication authentication) {
        var transaction = subscriptionService.cancel(request.getFundId(), authentication.getName());
        return new MessageResponse("Cancelación realizada con éxito. Transacción: " + transaction.getId());
    }
}