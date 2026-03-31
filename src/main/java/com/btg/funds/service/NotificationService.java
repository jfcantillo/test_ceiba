package com.btg.funds.service;

import com.btg.funds.domain.model.Client;
import com.btg.funds.domain.model.Fund;
import com.btg.funds.domain.model.Transaction;

public interface NotificationService {
    void notifySubscription(Client client, Fund fund, Transaction transaction);
}