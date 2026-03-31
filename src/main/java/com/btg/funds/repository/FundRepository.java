package com.btg.funds.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.btg.funds.domain.model.Fund;

public interface FundRepository extends MongoRepository<Fund, String> {
    Optional<Fund> findByName(String name);
}