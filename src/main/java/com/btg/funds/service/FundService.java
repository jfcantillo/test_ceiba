package com.btg.funds.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.btg.funds.domain.model.Fund;
import com.btg.funds.exception.ApiException;
import com.btg.funds.repository.FundRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FundService {

    private final FundRepository fundRepository;

    public List<Fund> findAllActive() {
        return fundRepository.findAll().stream().filter(Fund::isActive).toList();
    }

    public Fund findById(String fundId) {
        return fundRepository.findById(fundId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Fund not found"));
    }
}