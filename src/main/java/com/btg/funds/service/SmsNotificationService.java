package com.btg.funds.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.btg.funds.domain.model.Client;
import com.btg.funds.domain.model.Fund;
import com.btg.funds.domain.model.Transaction;

@Service
public class SmsNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(SmsNotificationService.class);

    @Override
    public void notifySubscription(Client client, Fund fund, Transaction transaction) {
        log.info("SMS sent to {} for fund {} with tx {}", client.getPhone(), fund.getName(), transaction.getId());
    }
}