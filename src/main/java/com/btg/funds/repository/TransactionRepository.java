package com.btg.funds.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.btg.funds.domain.model.Transaction;

public interface TransactionRepository extends MongoRepository<Transaction, String> {
    List<Transaction> findByClientIdOrderByCreatedAtDesc(String clientId);
}