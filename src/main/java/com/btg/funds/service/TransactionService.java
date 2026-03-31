package com.btg.funds.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.btg.funds.domain.model.Transaction;
import com.btg.funds.repository.TransactionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public Transaction save(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    public List<Transaction> findByClientId(String clientId) {
        return transactionRepository.findByClientIdOrderByCreatedAtDesc(clientId);
    }
}