package com.btg.funds.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.btg.funds.dto.response.FundResponse;
import com.btg.funds.service.FundService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/funds")
@RequiredArgsConstructor
public class FundController {

    private final FundService fundService;

    @GetMapping
    public List<FundResponse> findAll() {
        return fundService.findAllActive().stream()
                .map(fund -> FundResponse.builder()
                        .id(fund.getId())
                        .name(fund.getName())
                        .minimumAmount(fund.getMinimumAmount())
                        .category(fund.getCategory())
                        .active(fund.isActive())
                        .build())
                .toList();
    }
}