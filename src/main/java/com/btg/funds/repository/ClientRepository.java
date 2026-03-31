package com.btg.funds.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.btg.funds.domain.model.Client;

public interface ClientRepository extends MongoRepository<Client, String> {
    Optional<Client> findByEmail(String email);
    boolean existsByEmail(String email);
}